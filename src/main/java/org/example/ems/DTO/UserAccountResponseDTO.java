package org.example.ems.DTO;
import org.example.ems.Entity.UserRole;
import java.time.LocalDateTime;
public record UserAccountResponseDTO(Long id, String email, UserRole role, Long employeeId, String employeeName, boolean enabled, boolean accountLocked, LocalDateTime createdAt) {}
