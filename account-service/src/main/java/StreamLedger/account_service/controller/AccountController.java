package StreamLedger.account_service.controller;

import StreamLedger.account_service.client.CustomerClient;
import StreamLedger.account_service.dto.DepositRequest;
import StreamLedger.account_service.dto.StatementLine;
import StreamLedger.account_service.dto.TransferRequest;
import StreamLedger.account_service.entity.Account;
import StreamLedger.account_service.repository.AccountRepository;
import StreamLedger.account_service.repository.LedgerEntryRepository;
import StreamLedger.account_service.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.awt.print.Pageable;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accounts;
    private final LedgerService ledger;
    private final LedgerEntryRepository entries;
    private final CustomerClient customerClient;

    public AccountController(AccountRepository accounts, LedgerService ledger,
                             LedgerEntryRepository entries, CustomerClient customerClient) {
        this.accounts = accounts;
        this.ledger = ledger;
        this.entries = entries;
        this.customerClient = customerClient;
    }

    @PostMapping("/admin")
    @ResponseStatus(HttpStatus.CREATED)
    public Account open(@AuthenticationPrincipal Jwt jwt,
                        @RequestParam Long userId, @RequestParam Account.Type type) {
        if (type == Account.Type.SYSTEM) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        customerClient.requireVerified(userId, jwt.getTokenValue());
        if (accounts.findByUserId(userId).stream().anyMatch(a -> a.getType() == type)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        }
        String number = String.valueOf(RANDOM.nextLong(100_000_000_000L, 1_000_000_000_000L));
        return accounts.save(new Account(number, userId, type));
    }

    @GetMapping("/admin")
    public List<Account> all() {
        return accounts.findAll();
    }

    @GetMapping
    public List<Account> mine(@AuthenticationPrincipal Jwt jwt) {
        return accounts.findByUserId(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping("/transfer")
    public void transfer(@AuthenticationPrincipal Jwt jwt,
                         @RequestHeader("Idempotency-Key") UUID key,
                         @Valid @RequestBody TransferRequest r) {
        Long userId = Long.valueOf(jwt.getSubject());
        ledger.move(r.from(), r.to(), r.amount(), userId + ":" + key, userId);
    }

    @PostMapping("/deposit")
    public void deposit(@RequestHeader("Idempotency-Key") UUID key,
                        @Valid @RequestBody DepositRequest r) {
        ledger.move("000000000000", r.to(), r.amount(), "DEP:" + key, null);
    }

    @GetMapping("/{accountNumber}/transactions")
    public List<StatementLine> history(@AuthenticationPrincipal Jwt jwt,
                                       @PathVariable String accountNumber,
                                       @RequestParam(defaultValue = "0") int page) {
        Long userId = Long.valueOf(jwt.getSubject());
        Account account = accounts.findByUserId(userId).stream()
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return entries.findStatement(account.getId(),  PageRequest.of(page, 20));
    }
}
