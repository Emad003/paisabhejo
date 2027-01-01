package StreamLedger.account_service.controller;

import StreamLedger.account_service.entity.Beneficiary;
import StreamLedger.account_service.repository.AccountRepository;
import StreamLedger.account_service.repository.BeneficiaryRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/accounts/beneficiaries")
public class BeneficiaryController {

    public record Request(@NotBlank @Size(max = 50) String nickname,
                          @NotNull @Pattern(regexp = "\\d{12}") String accountNumber) { }

    private final BeneficiaryRepository beneficiaries;
    private final AccountRepository accounts;

    public BeneficiaryController(BeneficiaryRepository beneficiaries, AccountRepository accounts) {
        this.beneficiaries = beneficiaries;
        this.accounts = accounts;
    }

    @GetMapping
    public List<Beneficiary> list(@AuthenticationPrincipal Jwt jwt) {
        return beneficiaries.findByUserId(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Beneficiary add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request r) {
        if (accounts.findByAccountNumber(r.accountNumber()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account not found");
        }
        return beneficiaries.save(new Beneficiary(
                Long.valueOf(jwt.getSubject()), r.nickname(), r.accountNumber()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Beneficiary b = beneficiaries.findByIdAndUserId(id, Long.valueOf(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        beneficiaries.delete(b);
    }
}
