package org.example.ems.DTO;
import org.example.ems.Entity.UserRole;
public record AuthUserDTO(Long id, String email, UserRole role, Long employeeId, String employeeName, Long departmentId, String departmentName) {}
