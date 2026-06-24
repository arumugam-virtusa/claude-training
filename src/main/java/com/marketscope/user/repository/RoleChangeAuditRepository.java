package com.marketscope.user.repository;

import com.marketscope.user.RoleChangeAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoleChangeAuditRepository extends JpaRepository<RoleChangeAudit, UUID> {

    List<RoleChangeAudit> findAllByTargetUserId(UUID targetUserId);
}
