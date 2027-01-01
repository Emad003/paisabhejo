package StreamLedger.account_service;

import static org.assertj.core.api.Assertions.*;

import StreamLedger.account_service.entity.Account;
import StreamLedger.account_service.repository.AccountRepository;
import StreamLedger.account_service.repository.LedgerEntryRepository;
import StreamLedger.account_service.service.LedgerService;
import StreamLedger.account_service.service.OutboxPublisher;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/StreamLedger_accountDb_test?createDatabaseIfNotExist=true",
        "eureka.client.enabled=false",
        "app.jwt-secret=${JWT_SECRET}"
})
class LedgerServiceTest {

    @Autowired LedgerService ledger;
    @Autowired AccountRepository accounts;
    @Autowired LedgerEntryRepository entries;
    @MockitoBean OutboxPublisher publisher;   // keeps test events out of Kafka

    @Test
    void retriedTransferMovesMoneyOnce() {
        Account from = fundedAccount("100");
        Account to = fundedAccount("1");
        String key = UUID.randomUUID().toString();

        move(from, to, "30", key);
        move(from, to, "30", key);

        assertThat(balance(from)).isEqualByComparingTo("70");
        assertThat(entries.findStatement(from.getId(), PageRequest.of(0, 20))).hasSize(2);
    }

    @Test
    void cannotSpendMoreThanBalance() {
        Account from = fundedAccount("50");
        Account to = fundedAccount("1");

        assertThatThrownBy(() -> move(from, to, "80", UUID.randomUUID().toString()))
                .hasMessageContaining("Insufficient balance");
        assertThat(balance(from)).isEqualByComparingTo("50");
    }

    private Account fundedAccount(String amount) {
        var random = ThreadLocalRandom.current();
        String number = String.valueOf(random.nextLong(100_000_000_000L, 1_000_000_000_000L));
        Account account = accounts.save(
                new Account(number, random.nextLong(1, 1_000_000_000L), Account.Type.SAVINGS));
        ledger.move("000000000000", number, new BigDecimal(amount), UUID.randomUUID().toString(), null);
        return account;
    }

    private void move(Account from, Account to, String amount, String key) {
        ledger.move(from.getAccountNumber(), to.getAccountNumber(),
                new BigDecimal(amount), key, from.getUserId());
    }

    private BigDecimal balance(Account account) {
        return accounts.findById(account.getId()).orElseThrow().getBalance();
    }
}