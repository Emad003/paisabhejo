package StreamLedger.customer_service.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotNull @Pattern(regexp = "[6-9]\\d{9}") String phone,
        @NotNull @Past LocalDate dateOfBirth) {
}