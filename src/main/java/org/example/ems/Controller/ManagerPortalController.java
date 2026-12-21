package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.DTO.EmployeeFilterDTO;
import org.example.ems.DTO.EmployeeSummaryDTO;
import org.example.ems.DTO.ManagerDashboardDTO;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Service.ManagerPortalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasRole('MANAGER')")
public class ManagerPortalController {
    private final ManagerPortalService manager;
    public ManagerPortalController(ManagerPortalService manager) { this.manager = manager; }
    @GetMapping("/dashboard") public ManagerDashboardDTO dashboard(@AuthenticationPrincipal AppPrincipal principal) { return manager.dashboard(principal); }
    @GetMapping("/team") public List<EmployeeSummaryDTO> team(@AuthenticationPrincipal AppPrincipal principal) { return manager.team(principal); }
    @GetMapping("/team/{employeeId}") public EmployeeSummaryDTO member(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long employeeId) { return manager.getTeamMember(principal, employeeId); }
    @GetMapping("/team/filter") public Page<EmployeeSummaryDTO> filter(@AuthenticationPrincipal AppPrincipal principal, @ModelAttribute EmployeeFilterDTO filter,
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) { return manager.filter(principal, filter, pageable); }
}
