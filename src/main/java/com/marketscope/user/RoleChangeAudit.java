package com.marketscope.user;

import com.marketscope.domain.user.Role;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Append-only audit trail for admin-initiated role changes. See specs/user-management_spec.md
 * AC-02. Only RoleChangeService may write rows here (see
 * src/main/java/com/marketscope/user/CLAUDE.md).
 */
@Entity
@Table(name = "role_change_audit")
public class RoleChangeAudit {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID targetUserId;

    @Column(nullable = false)
    private UUID actorUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role previousRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role newRole;

    @Column(nullable = false)
    private Instant timestamp;

    protected RoleChangeAudit() {
        // JPA
    }

    public RoleChangeAudit(UUID targetUserId, UUID actorUserId, Role previousRole, Role newRole) {
        this.targetUserId = targetUserId;
        this.actorUserId = actorUserId;
        this.previousRole = previousRole;
        this.newRole = newRole;
        this.timestamp = Instant.now(); // server-set
    }

    public UUID getId() {
        return id;
    }

    public UUID getTargetUserId() {
        return targetUserId;
    }

    public UUID getActorUserId() {
        return actorUserId;
    }

    public Role getPreviousRole() {
        return previousRole;
    }

    public Role getNewRole() {
        return newRole;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
