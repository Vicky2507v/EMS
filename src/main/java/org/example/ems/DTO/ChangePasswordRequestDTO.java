package org.example.ems.DTO;
import jakarta.validation.constraints.NotBlank;
public record ChangePasswordRequestDTO(@NotBlank String currentPassword, @NotBlank String newPassword, @NotBlank String confirmPassword) {}
