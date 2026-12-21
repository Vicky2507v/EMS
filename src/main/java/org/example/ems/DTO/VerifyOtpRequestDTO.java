package org.example.ems.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record VerifyOtpRequestDTO(@NotBlank String requestId, @NotBlank @Pattern(regexp = "\\d{6}", message = "Enter the six-digit code") String otp) {}
