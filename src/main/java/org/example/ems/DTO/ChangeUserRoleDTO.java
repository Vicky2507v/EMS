package org.example.ems.DTO;
import jakarta.validation.constraints.NotNull;
import org.example.ems.Entity.UserRole;
public record ChangeUserRoleDTO(@NotNull UserRole role, Long employeeId) {}
