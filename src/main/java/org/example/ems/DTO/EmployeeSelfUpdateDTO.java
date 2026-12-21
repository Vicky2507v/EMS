package org.example.ems.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record EmployeeSelfUpdateDTO(@NotBlank @Size(max=255) String phone, @Size(max=1000) String address, @Size(max=50) String emergencyContact) {}
