package com.marketscope.user.controller;

import com.marketscope.user.User;
import com.marketscope.user.dto.UserDtos.*;
import com.marketscope.user.repository.UserRepository;
import com.marketscope.user.service.AccountStatusService;
import com.marketscope.user.service.RoleChangeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * specs/user-management_spec.md AC-02. Every method here is ADMIN-only, both via @PreAuthorize
 * and independently verified by tests/architecture/RoleBoundaryTest.java.
 */
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserRepository userRepository;
    private final RoleChangeService roleChangeService;
    private final AccountStatusService accountStatusService;

    public AdminUserController(
            UserRepository userRepository,
            RoleChangeService roleChangeService,
            AccountStatusService accountStatusService) {
        this.userRepository = userRepository;
        this.roleChangeService = roleChangeService;
        this.accountStatusService = accountStatusService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse changeRole(
            @PathVariable UUID id,
            @RequestBody RoleChangeRequest request,
            Authentication authentication) {
        UUID actorId = UUID.fromString(authentication.getName());
        User updated = roleChangeService.changeRole(id, actorId, request.newRole());
        return UserResponse.from(updated);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse changeStatus(@PathVariable UUID id, @RequestBody StatusChangeRequest request) {
        User updated = accountStatusService.changeStatus(id, request.newStatus());
        return UserResponse.from(updated);
    }
}
