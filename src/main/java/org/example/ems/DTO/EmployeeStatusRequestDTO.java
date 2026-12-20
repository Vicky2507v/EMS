package org.example.ems.DTO;

import jakarta.validation.constraints.NotNull;
import org.example.ems.Entity.EmploymentStatus;
import java.time.LocalDate;

public class EmployeeStatusRequestDTO {
    @NotNull
    private EmploymentStatus status;
    private LocalDate exitDate;
    public EmploymentStatus getStatus() { return status; }
    public void setStatus(EmploymentStatus status) { this.status = status; }
    public LocalDate getExitDate() { return exitDate; }
    public void setExitDate(LocalDate exitDate) { this.exitDate = exitDate; }
}
