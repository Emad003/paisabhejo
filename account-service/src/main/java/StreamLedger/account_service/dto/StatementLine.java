package StreamLedger.account_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementLine(Long transactionId, BigDecimal amount, Instant createdAt) {
}
