package com.marketscope.user.service;

import com.marketscope.domain.user.LastAdminGuard;
import com.marketscope.domain.user.Role;
import com.marketscope.user.RoleChangeAudit;
import com.marketscope.user.User;
import com.marketscope.user.repository.RoleChangeAuditRepository;
import com.marketscope.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * The only class permitted to write RoleChangeAudit rows (see
 * src/main/java/com/marketscope/user/CLAUDE.md). Implements AC-02: every admin-initiated role
 * change is audited with actor and timestamp, and AC-02's edge case: changing the last
 * remaining ADMIN's role away from ADMIN is rejected (LastAdminGuard).
 */
@Service
public class RoleChangeService {

    private final UserRepository userRepository;
    private final RoleChangeAuditRepository auditRepository;
    private final LastAdminGuard lastAdminGuard;

    public RoleChangeService(
            UserRepository userRepository,
            RoleChangeAuditRepository auditRepository,
            LastAdminGuard lastAdminGuard) {
        this.userRepository = userRepository;
        this.auditRepository = auditRepository;
        this.lastAdminGuard = lastAdminGuard;
    }

    @Transactional
    public User changeRole(UUID targetUserId, UUID actorUserId, Role newRole) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + targetUserId));

        Role previousRole = target.getRole();
        boolean targetIsCurrentlyAdmin = previousRole == Role.ADMIN;
        long otherAdminCount = userRepository.countByRole(Role.ADMIN) - (targetIsCurrentlyAdmin ? 1 : 0);

        lastAdminGuard.assertChangeDoesNotLockOutAdmins(targetIsCurrentlyAdmin, newRole, otherAdminCount);

        target.setRole(newRole);
        userRepository.save(target);

        RoleChangeAudit audit = new RoleChangeAudit(targetUserId, actorUserId, previousRole, newRole);
        auditRepository.save(audit);

        return target;
    }
}
