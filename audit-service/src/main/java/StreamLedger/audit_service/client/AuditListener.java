package StreamLedger.audit_service.client;

import StreamLedger.audit_service.dto.TransferEvent;
import StreamLedger.audit_service.entity.AuditRecord;
import StreamLedger.audit_service.repository.AuditRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AuditListener {
    private final AuditRepository records;
    private final JsonMapper json;   // tools.jackson.databind.json.JsonMapper

    public AuditListener(AuditRepository records, JsonMapper json) {
        this.records = records;
        this.json = json;
    }

    @KafkaListener(topics = "transfers")
    public void onTransfer(String payload) {
        TransferEvent e = json.readValue(payload, TransferEvent.class);
        if (records.existsById(e.transactionId())) return;   // duplicate
        records.save(new AuditRecord(e.transactionId(),
                "Rs " + e.amount() + " from " + e.from() + " to " + e.to()));
    }
}