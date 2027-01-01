package StreamLedger.audit_service.repository;

import StreamLedger.audit_service.entity.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<AuditRecord, Long> {
    List<AuditRecord> findTop50ByOrderByRecordedAtDesc();
}