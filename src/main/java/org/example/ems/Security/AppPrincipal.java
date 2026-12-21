package org.example.ems.Security;
import org.example.ems.Entity.UserRole;
public record AppPrincipal(Long userId, String email, UserRole role, Long employeeId) {}
