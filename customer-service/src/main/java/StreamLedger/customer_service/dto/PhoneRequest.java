package StreamLedger.customer_service.dto;

import jakarta.validation.constraints.*;

public record PhoneRequest(@NotNull @Pattern(regexp = "[6-9]\\d{9}") String phone) {
}