package StreamLedger.account_service.repository;

import StreamLedger.account_service.entity.OutboxEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findTop50BySentFalseOrderById();
}