package StreamLedger.notification_service.repository;

import StreamLedger.notification_service.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByUserIdAndTransactionId(Long userId, Long transactionId);

    List<Notification> findTop10ByUserIdOrderByIdDesc(Long userId);
}