package org.example.ems.DTO;
import jakarta.validation.constraints.NotBlank;
public record ResetPasswordRequestDTO(@NotBlank String resetToken, @NotBlank String newPassword, @NotBlank String confirmPassword) {}
