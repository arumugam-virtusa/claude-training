package com.marketscope.user.dto;

import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class UserDtos {

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 128, message = "Password must be at least 8 characters") String password
    ) {
        // Note: any client-supplied createdAt/role/status would be ignored even if present —
        // this DTO doesn't even expose those fields, so there is nothing to ignore (AC-01).
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {
    }

    public record LoginResponse(String token) {
    }

    public record UserResponse(
            UUID id,
            String email,
            Role role,
            AccountStatus status,
            BigDecimal availableCash,
            Instant createdAt
    ) {
        public static UserResponse from(com.marketscope.user.User user) {
            return new UserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getRole(),
                    user.getStatus(),
                    user.getAvailableCash(),
                    user.getCreatedAt()
            );
        }
    }

    public record RoleChangeRequest(Role newRole) {
    }

    public record StatusChangeRequest(AccountStatus newStatus) {
    }
}
