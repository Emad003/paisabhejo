package StreamLedger.account_service.repository;

import StreamLedger.account_service.dto.StatementLine;
import StreamLedger.account_service.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    @Query("""
        select new StreamLedger.account_service.dto.StatementLine(t.id, e.amount, t.createdAt)
        from LedgerEntry e join LedgerTransaction t on t.id = e.transactionId
        where e.accountId = :accountId
        order by e.id desc
        """)
    List<StatementLine> findStatement(@Param("accountId") Long accountId, Pageable pageable);
}