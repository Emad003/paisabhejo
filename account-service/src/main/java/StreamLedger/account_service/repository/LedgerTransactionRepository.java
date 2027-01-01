package StreamLedger.account_service.repository;

import StreamLedger.account_service.entity.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long> {
    boolean existsByIdempotencyKey(String idempotencyKey);
}
