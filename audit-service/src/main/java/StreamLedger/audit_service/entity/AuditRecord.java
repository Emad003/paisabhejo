package StreamLedger.audit_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_records")
public class AuditRecord {
    @Id
    private Long transactionId;
    private String details;
    private Instant recordedAt;

    protected AuditRecord() { }
    public AuditRecord(Long transactionId, String details) {
        this.transactionId = transactionId;
        this.details = details;
        this.recordedAt = Instant.now();
    }

    public Long getTransactionId() { return transactionId; }
    public String getDetails() { return details; }
    public Instant getRecordedAt() { return recordedAt; }
}