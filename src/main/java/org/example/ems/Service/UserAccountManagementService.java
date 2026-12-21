package org.example.ems.Service;

import org.example.ems.DTO.*;
import org.example.ems.Entity.*;
import org.example.ems.Exception.AuthException;
import org.example.ems.Repository.EmployeeRepository;
import org.example.ems.Repository.UserAccountRepository;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Security.PasswordPolicy;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserAccountManagementService {
    private final UserAccountRepository users;
    private final EmployeeRepository employees;
    private final PasswordEncoder passwords;
    private final PasswordPolicy passwordPolicy;
    private final AuthService authService;
    public UserAccountManagementService(UserAccountRepository users, EmployeeRepository employees, PasswordEncoder passwords,
                                       PasswordPolicy passwordPolicy, AuthService authService) {
        this.users = users; this.employees = employees; this.passwords = passwords; this.passwordPolicy = passwordPolicy; this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<UserAccountResponseDTO> listAccounts() { return users.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList(); }

    @Transactional
    public UserAccountResponseDTO create(CreateUserAccountDTO dto) {
        if (users.findByEmailIgnoreCase(dto.email()).isPresent()) throw new AuthException(HttpStatus.CONFLICT, "An account with this email already exists.");
        passwordPolicy.validate(dto.password());
        UserAccount account = new UserAccount(); account.setEmail(dto.email()); account.setPasswordHash(passwords.encode(dto.password()));
        account.setRole(dto.role()); account.setEnabled(true); account.setAccountLocked(false); account.setEmployee(resolveEmployee(dto.role(), dto.employeeId(), dto.email()));
        return toDto(users.save(account));
    }

    @Transactional
    public UserAccountResponseDTO changeRole(Long id, ChangeUserRoleDTO dto, AppPrincipal actor) {
        UserAccount account = requireUser(id);
        if (account.getId().equals(actor.userId())) throw new AuthException(HttpStatus.CONFLICT, "You cannot change your own role.");
        account.setEmployee(resolveEmployee(dto.role(), dto.employeeId(), account.getEmail()));
        account.setRole(dto.role()); authService.invalidateUserSessions(account);
        return toDto(account);
    }

    @Transactional
    public UserAccountResponseDTO setEnabled(Long id, boolean enabled, AppPrincipal actor) {
        UserAccount account = requireUser(id);
        if (account.getId().equals(actor.userId()) && !enabled) throw new AuthException(HttpStatus.CONFLICT, "You cannot disable your own account.");
        if (!enabled && account.getRole() == UserRole.HR_ADMIN && users.findByRoleAndEnabledTrue(UserRole.HR_ADMIN).size() <= 1)
            throw new AuthException(HttpStatus.CONFLICT, "At least one active HR administrator must remain.");
        account.setEnabled(enabled);
        if (!enabled) authService.invalidateUserSessions(account);
        return toDto(account);
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummaryDTO> eligibleManagers(Long departmentId) {
        return users.findByRoleAndEnabledTrue(UserRole.MANAGER).stream()
                .filter(user -> user.getEmployee() != null && user.getEmployee().getEmploymentStatus() == EmploymentStatus.ACTIVE
                        && user.getEmployee().getDepartment() != null && user.getEmployee().getDepartment().getId().equals(departmentId))
                .map(user -> summary(user.getEmployee())).toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummaryDTO> eligibleManagers() {
        return users.findByRoleAndEnabledTrue(UserRole.MANAGER).stream()
                .filter(user -> user.getEmployee() != null && user.getEmployee().getEmploymentStatus() == EmploymentStatus.ACTIVE
                        && user.getEmployee().getDepartment() != null)
                .map(user -> summary(user.getEmployee())).toList();
    }

    @Transactional(readOnly = true)
    public void validateManagerForDepartment(Long managerId, Long departmentId) {
        UserAccount user = users.findByEmployee_Id(managerId)
                .filter(UserAccount::isEnabled).filter(account -> account.getRole() == UserRole.MANAGER)
                .orElseThrow(() -> new AuthException(HttpStatus.BAD_REQUEST, "The selected reporting manager must have an active Manager account."));
        Employee manager = user.getEmployee();
        if (manager == null || manager.getEmploymentStatus() != EmploymentStatus.ACTIVE || manager.getDepartment() == null
                || departmentId == null || !manager.getDepartment().getId().equals(departmentId))
            throw new AuthException(HttpStatus.BAD_REQUEST, "The reporting manager must be active and belong to the employee's department.");
    }

    private Employee resolveEmployee(UserRole role, Long employeeId, String email) {
        if (role == UserRole.HR_ADMIN) {
            if (employeeId != null) throw new AuthException(HttpStatus.BAD_REQUEST, "HR administrator accounts are not linked to employee records.");
            return null;
        }
        if (employeeId == null) throw new AuthException(HttpStatus.BAD_REQUEST, "Manager and employee accounts must be linked to an employee record.");
        Employee employee = employees.findById(employeeId).orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "Employee record not found."));
        if (!employee.getEmail().equalsIgnoreCase(email)) throw new AuthException(HttpStatus.BAD_REQUEST, "The account email must match the linked employee email.");
        if (employee.getDepartment() == null) throw new AuthException(HttpStatus.BAD_REQUEST, "The linked employee must belong to a department.");
        if (role == UserRole.MANAGER && employee.getEmploymentStatus() != EmploymentStatus.ACTIVE)
            throw new AuthException(HttpStatus.BAD_REQUEST, "Only active employees can have a Manager account.");
        return employee;
    }
    private UserAccount requireUser(Long id) { return users.findWithEmployeeById(id).orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "User account not found.")); }
    private UserAccountResponseDTO toDto(UserAccount user) {
        return new UserAccountResponseDTO(user.getId(), user.getEmail(), user.getRole(),
                user.getEmployee() == null ? null : user.getEmployee().getId(), user.getEmployee() == null ? null : user.getEmployee().getName(),
                user.isEnabled(), user.isAccountLocked(), user.getCreatedAt());
    }
    private EmployeeSummaryDTO summary(Employee employee) {
        EmployeeSummaryDTO dto = new EmployeeSummaryDTO(); dto.setId(employee.getId()); dto.setName(employee.getName());
        dto.setEmail(employee.getEmail()); dto.setDesignation(employee.getDesignation()); dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setDepartmentName(employee.getDepartment() == null ? null : employee.getDepartment().getName());
        dto.setEmploymentStatus(employee.getEmploymentStatus()); dto.setProfilePhotoUrl(employee.getProfilePhotoUrl());
        dto.setManagerName(employee.getManager() == null ? null : employee.getManager().getName()); return dto;
    }
}
