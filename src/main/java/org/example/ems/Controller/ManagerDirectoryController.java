package org.example.ems.Controller;

import org.example.ems.DTO.EmployeeSummaryDTO;
import org.example.ems.Service.UserAccountManagementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/managers")
@PreAuthorize("hasRole('HR_ADMIN')")
public class ManagerDirectoryController {
    private final UserAccountManagementService accounts;
    public ManagerDirectoryController(UserAccountManagementService accounts) { this.accounts = accounts; }
    @GetMapping public List<EmployeeSummaryDTO> all() { return accounts.eligibleManagers(); }
    @GetMapping("/department/{departmentId}")
    public List<EmployeeSummaryDTO> byDepartment(@PathVariable Long departmentId) { return accounts.eligibleManagers(departmentId); }
}
