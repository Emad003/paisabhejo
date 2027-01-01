package StreamLedger.notification_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_notifications")
public class Notification {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long transactionId;
    private String message;

    protected Notification() { }

    public Notification(Long userId, Long transactionId, String message) {
        this.userId = userId;
        this.transactionId = transactionId;
        this.message = message;
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
}