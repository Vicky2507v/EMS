package org.example.ems.DTO;

import org.example.ems.Entity.EmploymentStatus;
import org.example.ems.Entity.EmploymentType;
import java.time.LocalDate;

public class EmployeeFilterDTO {
    private String name;
    private String employeeCode;
    private Long departmentId;
    private String designation;
    private EmploymentStatus status;
    private EmploymentType employmentType;
    private LocalDate joiningDateFrom;
    private LocalDate joiningDateTo;
    private Long managerId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public EmploymentStatus getStatus() { return status; }
    public void setStatus(EmploymentStatus status) { this.status = status; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public void setEmploymentType(EmploymentType employmentType) { this.employmentType = employmentType; }
    public LocalDate getJoiningDateFrom() { return joiningDateFrom; }
    public void setJoiningDateFrom(LocalDate joiningDateFrom) { this.joiningDateFrom = joiningDateFrom; }
    public LocalDate getJoiningDateTo() { return joiningDateTo; }
    public void setJoiningDateTo(LocalDate joiningDateTo) { this.joiningDateTo = joiningDateTo; }
    public Long getManagerId() { return managerId; }
    public void setManagerId(Long managerId) { this.managerId = managerId; }
}
