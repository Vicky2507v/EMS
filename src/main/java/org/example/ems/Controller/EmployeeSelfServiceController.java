package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.DTO.DepartmentSummaryDTO;
import org.example.ems.DTO.EmployeeHistoryDTO;
import org.example.ems.DTO.EmployeeRequestDTO;
import org.example.ems.DTO.EmployeeResponseDTO;
import org.example.ems.DTO.EmployeeSelfUpdateDTO;
import org.example.ems.Entity.Employee;
import org.example.ems.Entity.EmployeeHistory;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.EmployeeHistoryRepository;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/me")
@PreAuthorize("hasRole('EMPLOYEE') or hasRole('MANAGER')")
public class EmployeeSelfServiceController {
    private final EmployeeService employees;
    private final EmployeeRepository employeeRepository;
    private final EmployeeHistoryRepository historyRepository;
    public EmployeeSelfServiceController(EmployeeService employees, EmployeeRepository employeeRepository, EmployeeHistoryRepository historyRepository) {
        this.employees = employees; this.employeeRepository = employeeRepository; this.historyRepository = historyRepository;
    }
    @GetMapping("/profile") public EmployeeResponseDTO profile(@AuthenticationPrincipal AppPrincipal principal) {
        return employees.getEmployeeProfile(requireEmployeeId(principal));
    }
    @PutMapping("/profile") public EmployeeResponseDTO update(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody EmployeeSelfUpdateDTO request) {
        Long employeeId = requireEmployeeId(principal);
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "Employee profile not found."));
        boolean duplicate = employeeRepository.findByPhone(request.phone()).stream().anyMatch(other -> !other.getId().equals(employeeId));
        if (duplicate) throw new AuthException(HttpStatus.CONFLICT, "That phone number is already used by another employee.");
        audit(employee, "phone", employee.getPhone(), request.phone(), principal.email());
        audit(employee, "address", employee.getAddress(), request.address(), principal.email());
        audit(employee, "emergencyContact", employee.getEmergencyContact(), request.emergencyContact(), principal.email());
        employee.setPhone(request.phone().trim()); employee.setAddress(request.address()); employee.setEmergencyContact(request.emergencyContact());
        employeeRepository.save(employee);
        return employees.getEmployeeProfile(employeeId);
    }
    @GetMapping("/history") public List<EmployeeHistoryDTO> history(@AuthenticationPrincipal AppPrincipal principal) {
        return employees.getEmployeeHistory(requireEmployeeId(principal));
    }
    @GetMapping("/department") public DepartmentSummaryDTO department(@AuthenticationPrincipal AppPrincipal principal) {
        EmployeeResponseDTO employee = employees.getEmployeeProfile(requireEmployeeId(principal));
        if (employee.getDepartmentId() == null) throw new AuthException(HttpStatus.NOT_FOUND, "No department is assigned to this employee.");
        return new DepartmentSummaryDTO(employee.getDepartmentId(), employee.getDepartmentName(), null);
    }
    private Long requireEmployeeId(AppPrincipal principal) {
        if (principal == null || principal.employeeId() == null) throw new AuthException(HttpStatus.FORBIDDEN, "This account is not linked to an employee profile.");
        return principal.employeeId();
    }
    private void audit(Employee employee, String field, String oldValue, String newValue, String actor) {
        if (Objects.equals(oldValue, newValue)) return;
        EmployeeHistory history = new EmployeeHistory(); history.setEmployee(employee); history.setFieldName(field);
        history.setOldValue(oldValue); history.setNewValue(newValue); history.setChangedBy(actor); historyRepository.save(history);
    }
}
