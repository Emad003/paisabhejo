package StreamLedger.customer_service.controller;

import StreamLedger.customer_service.dto.CustomerRequest;
import StreamLedger.customer_service.dto.KycDecision;
import StreamLedger.customer_service.dto.PhoneRequest;
import StreamLedger.customer_service.entity.Customer;
import StreamLedger.customer_service.repository.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customers;

    public CustomerController(CustomerRepository customers) {
        this.customers = customers;
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@AuthenticationPrincipal Jwt jwt,
                           @Valid @RequestBody CustomerRequest r) {
        try {
            return customers.save(new Customer(Long.valueOf(jwt.getSubject()),
                    r.fullName(), r.phone(), r.dateOfBirth()));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Profile or phone already exists");
        }
    }

    @GetMapping("/me")
    public Customer get(@AuthenticationPrincipal Jwt jwt) {
        return customers.findByUserId(Long.valueOf(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/admin/pending")
    public List<Customer> pending() {
        return customers.findByKycStatus(Customer.KycStatus.PENDING);
    }

    @PutMapping("/admin/{id}/kyc")
    @Transactional
    public Customer decide(@PathVariable Long id, @Valid @RequestBody KycDecision request) {
        Customer customer = customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try {
            customer.decideKyc(request.status());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        return customer;
    }

    @PutMapping("/me/phone")
    public Customer changePhone(@AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody PhoneRequest request) {
        Customer customer = get(jwt);
        customer.changePhone(request.phone());
        try {
            return customers.saveAndFlush(customer);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone already in use");
        }
    }

    @GetMapping("/admin/verified")
    public List<Customer> verified() {
        return customers.findByKycStatus(Customer.KycStatus.VERIFIED);
    }

    @GetMapping("/admin/user/{userId}")
    public Customer byUser(@PathVariable Long userId) {
        return customers.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}