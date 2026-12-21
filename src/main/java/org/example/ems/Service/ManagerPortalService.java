package org.example.ems.Service;

import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeSummaryDTO;
import org.example.ems.DTO.ManagerDashboardDTO;
import org.example.ems.Entity.Employee;
import org.example.ems.Entity.EmploymentStatus;
import org.example.ems.Entity.UserAccount;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Repository.EmployeeSpecifications;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.AppPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ManagerPortalService {
    private final UserAccountRepository users;
    private final EmployeeRepository employees;
    public ManagerPortalService(UserAccountRepository users, EmployeeRepository employees) { this.users = users; this.employees = employees; }

    @Transactional(readOnly = true)
    public ManagerDashboardDTO dashboard(AppPrincipal principal) {
        Employee manager = managerEmployee(principal);
        List<Employee> team = employees.findByManager_IdAndDepartment_Id(manager.getId(), manager.getDepartment().getId());
        long active = team.stream().filter(e -> e.getEmploymentStatus() == EmploymentStatus.ACTIVE).count();
        long leave = team.stream().filter(e -> e.getEmploymentStatus() == EmploymentStatus.ON_LEAVE).count();
        return new ManagerDashboardDTO(manager.getName(), manager.getDepartment().getName(), team.size(), active, leave);
    }
    @Transactional(readOnly = true)
    public List<EmployeeSummaryDTO> team(AppPrincipal principal) {
        Employee manager = managerEmployee(principal);
        return employees.findByManager_IdAndDepartment_Id(manager.getId(), manager.getDepartment().getId()).stream().map(this::summary).toList();
    }
    @Transactional(readOnly = true)
    public EmployeeSummaryDTO getTeamMember(AppPrincipal principal, Long employeeId) {
        Employee manager = managerEmployee(principal);
        Employee employee = employees.findById(employeeId).filter(e -> e.getManager() != null && e.getManager().getId().equals(manager.getId())
                        && e.getDepartment() != null && e.getDepartment().getId().equals(manager.getDepartment().getId()))
                .orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "Team member not found."));
        return summary(employee);
    }
    @Transactional(readOnly = true)
    public Page<EmployeeSummaryDTO> filter(AppPrincipal principal, EmployeeFilterDTO clientFilter, Pageable pageable) {
        Employee manager = managerEmployee(principal);
        EmployeeFilterDTO safe = new EmployeeFilterDTO();
        safe.setName(clientFilter.getName()); safe.setEmployeeCode(clientFilter.getEmployeeCode()); safe.setDesignation(clientFilter.getDesignation());
        safe.setStatus(clientFilter.getStatus()); safe.setEmploymentType(clientFilter.getEmploymentType());
        safe.setJoiningDateFrom(clientFilter.getJoiningDateFrom()); safe.setJoiningDateTo(clientFilter.getJoiningDateTo());
        safe.setManagerId(manager.getId()); safe.setDepartmentId(manager.getDepartment().getId());
        return employees.findAll(EmployeeSpecifications.matching(safe), pageable).map(this::summary);
    }
    private Employee managerEmployee(AppPrincipal principal) {
        UserAccount account = users.findWithEmployeeById(principal.userId()).orElseThrow(() -> new AuthException(HttpStatus.FORBIDDEN, "A linked manager account is required."));
        if (account.getEmployee() == null || account.getEmployee().getDepartment() == null || account.getEmployee().getEmploymentStatus() != EmploymentStatus.ACTIVE)
            throw new AuthException(HttpStatus.FORBIDDEN, "An active employee and department are required for manager access.");
        return account.getEmployee();
    }
    private EmployeeSummaryDTO summary(Employee employee) {
        EmployeeSummaryDTO dto = new EmployeeSummaryDTO(); dto.setId(employee.getId()); dto.setEmployeeCode(employee.getEmployeeCode()); dto.setName(employee.getName());
        dto.setEmail(employee.getEmail()); dto.setDesignation(employee.getDesignation()); dto.setEmploymentStatus(employee.getEmploymentStatus());
        dto.setProfilePhotoUrl(employee.getProfilePhotoUrl()); dto.setDepartmentName(employee.getDepartment() == null ? null : employee.getDepartment().getName());
        dto.setManagerName(employee.getManager() == null ? null : employee.getManager().getName()); return dto;
    }
}
