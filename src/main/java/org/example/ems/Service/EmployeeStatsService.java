package org.example.ems.Service;
import org.example.ems.DTO.EmployeeStatsDTO;
import org.example.ems.Entity.EmploymentStatus;
import org.example.ems.Repository.DepartmentRepository;
import org.example.ems.Repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class EmployeeStatsService {
    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    public EmployeeStatsService(EmployeeRepository employees, DepartmentRepository departments) { this.employees = employees; this.departments = departments; }
    @Transactional(readOnly = true)
    public EmployeeStatsDTO stats() { return new EmployeeStatsDTO(employees.count(), employees.countByEmploymentStatus(EmploymentStatus.ACTIVE), employees.countByEmploymentStatus(EmploymentStatus.ON_LEAVE), departments.count()); }
}
