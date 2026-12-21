package org.example.ems.Controller;

import jakarta.validation.Valid;
import org.example.ems.DTO.*;
import org.example.ems.Security.AppPrincipal;
import org.example.ems.Service.UserAccountManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('HR_ADMIN')")
public class UserAccountController {
    private final UserAccountManagementService users;
    public UserAccountController(UserAccountManagementService users) { this.users = users; }
    @GetMapping public List<UserAccountResponseDTO> list() { return users.listAccounts(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserAccountResponseDTO create(@Valid @RequestBody CreateUserAccountDTO dto) { return users.create(dto); }
    @PatchMapping("/{id}/role") public UserAccountResponseDTO changeRole(@PathVariable Long id, @Valid @RequestBody ChangeUserRoleDTO dto, @AuthenticationPrincipal AppPrincipal actor) { return users.changeRole(id, dto, actor); }
    @PatchMapping("/{id}/enabled") public UserAccountResponseDTO enabled(@PathVariable Long id, @Valid @RequestBody SetUserEnabledDTO dto, @AuthenticationPrincipal AppPrincipal actor) { return users.setEnabled(id, dto.enabled(), actor); }
}
