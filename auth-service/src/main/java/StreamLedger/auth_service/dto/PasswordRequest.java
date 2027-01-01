package StreamLedger.auth_service.dto;

import jakarta.validation.constraints.*;

public record PasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword) {
}