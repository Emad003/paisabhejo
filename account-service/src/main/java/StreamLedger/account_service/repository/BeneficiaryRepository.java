package StreamLedger.account_service.repository;


import StreamLedger.account_service.entity.Beneficiary;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByUserId(Long userId);
    Optional<Beneficiary> findByIdAndUserId(Long id, Long userId);
}