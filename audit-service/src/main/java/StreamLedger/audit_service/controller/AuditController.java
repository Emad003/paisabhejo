package StreamLedger.audit_service.controller;

import StreamLedger.audit_service.entity.AuditRecord;
import StreamLedger.audit_service.repository.AuditRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    private final AuditRepository records;

    public AuditController(AuditRepository records) {
        this.records = records;
    }

    @GetMapping
    public List<AuditRecord> latest() {
        return records.findTop50ByOrderByRecordedAtDesc();
    }
}