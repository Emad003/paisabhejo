package StreamLedger.customer_service.repository;


import StreamLedger.customer_service.entity.Customer;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);
    List<Customer> findByKycStatus(Customer.KycStatus status);
}
