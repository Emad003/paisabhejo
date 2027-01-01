package StreamLedger.notification_service.dto;

import java.math.BigDecimal;

public record TransferEvent(Long transactionId, String from, String to, BigDecimal amount,
                            Long fromUserId, Long toUserId) { }