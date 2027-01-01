package StreamLedger.account_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String payload;
    private boolean sent;

    protected OutboxEvent() { }
    public OutboxEvent(String payload) { this.payload = payload; }
    public String getPayload() { return payload; }
    public void markSent() { this.sent = true; }
}