package com.marketscope.user.service;

import com.marketscope.domain.user.AccountStatus;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Admin-only suspend/reactivate operations — see §6.2 of docs/business-case.md ("User
 * Management Console").
 */
@Service
public class AccountStatusService {

    private final UserRepository userRepository;

    public AccountStatusService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User changeStatus(UUID targetUserId, AccountStatus newStatus) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + targetUserId));
        target.setStatus(newStatus);
        return userRepository.save(target);
    }
}
