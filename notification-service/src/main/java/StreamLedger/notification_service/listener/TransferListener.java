package StreamLedger.notification_service.listener;

import StreamLedger.notification_service.dto.TransferEvent;
import StreamLedger.notification_service.entity.Notification;
import StreamLedger.notification_service.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class TransferListener {

    private static final Logger log = LoggerFactory.getLogger(TransferListener.class);
    private final NotificationRepository notifications;
    private final JsonMapper json;

    public TransferListener(NotificationRepository notifications, JsonMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "transfers")
    public void onTransfer(String payload) {
        TransferEvent event = json.readValue(payload, TransferEvent.class);

        save(event.fromUserId(), event, "Rs " + event.amount() + " sent to " + event.to());

        String received = event.fromUserId() != null && event.fromUserId() == 0
                ? "Rs " + event.amount() + " deposited to your account"
                : "Rs " + event.amount() + " received from " + event.from();
        save(event.toUserId(), event, received);
    }
    private void save(Long userId, TransferEvent e, String message) {
        if (userId == null || userId == 0) return;
        if (notifications.existsByUserIdAndTransactionId(userId, e.transactionId())) return;
        notifications.save(new Notification(userId, e.transactionId(), message));
    }
}