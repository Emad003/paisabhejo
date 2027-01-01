package StreamLedger.account_service.service;

import StreamLedger.account_service.dto.TransferEvent;
import StreamLedger.account_service.entity.Account;
import StreamLedger.account_service.entity.LedgerEntry;
import StreamLedger.account_service.entity.LedgerTransaction;
import StreamLedger.account_service.entity.OutboxEvent;
import StreamLedger.account_service.repository.AccountRepository;
import StreamLedger.account_service.repository.LedgerEntryRepository;
import StreamLedger.account_service.repository.LedgerTransactionRepository;
import StreamLedger.account_service.repository.OutboxRepository;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class LedgerService {

    private final AccountRepository accounts;
    private final LedgerTransactionRepository transactions;
    private final LedgerEntryRepository entries;
    private final OutboxRepository outbox;
    private final JsonMapper json;

    public LedgerService(AccountRepository accounts, LedgerTransactionRepository transactions,
                         LedgerEntryRepository entries, OutboxRepository outbox, JsonMapper json) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.entries = entries;
        this.outbox = outbox;
        this.json = json;
    }

    // ownerId is null for a deposit made by staff
    @Transactional
    public void move(String from, String to, BigDecimal amount, String key, Long ownerId) {
        if (from.equals(to)) throw bad("Accounts must differ");

        // always lock in the same order, to prevent deadlocks
        boolean fromFirst = from.compareTo(to) < 0;
        Account first = lock(fromFirst ? from : to);
        Account second = lock(fromFirst ? to : from);
        Account source = fromFirst ? first : second;
        Account target = fromFirst ? second : first;

        if (ownerId != null && (!ownerId.equals(source.getUserId())
                || target.getType() == Account.Type.SYSTEM)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (transactions.existsByIdempotencyKey(key)) return;  // already done

        source.apply(amount.negate());
        target.apply(amount);

        Long txId = transactions.save(new LedgerTransaction(key)).getId();
        entries.save(new LedgerEntry(txId, source.getId(), amount.negate()));
        entries.save(new LedgerEntry(txId, target.getId(), amount));
        outbox.save(new OutboxEvent(json.writeValueAsString(
                new TransferEvent(txId, from, to, amount, source.getUserId(), target.getUserId()))));
    }

    private Account lock(String number) {
        return accounts.findByAccountNumber(number).orElseThrow(() -> bad("Account not found"));
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}