package StreamLedger.customer_service.dto;

import StreamLedger.customer_service.entity.Customer;
import jakarta.validation.constraints.NotNull;

public record KycDecision(@NotNull Customer.KycStatus status) {
}