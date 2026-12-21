package org.example.ems.DTO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.ems.Entity.UserRole;
public record CreateUserAccountDTO(@NotBlank @Email String email, @NotBlank String password, @NotNull UserRole role, Long employeeId) {}
