package StreamLedger.account_service.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "ledger_transactions")
public class LedgerTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String idempotencyKey;

    @Column(insertable = false, updatable = false)
    private Instant createdAt;

    protected LedgerTransaction() { }
    public LedgerTransaction(String key) { this.idempotencyKey = key; }
    public Long getId() { return id; }
}
