package com.marketscope.user.service;

import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * See specs/user-management_spec.md AC-01 and
 * src/main/java/com/marketscope/user/CLAUDE.md.
 */
@Service
public class UserService {

    private static final BigDecimal SEED_AVAILABLE_CASH = new BigDecimal("100000.00"); // synthetic, per Synthetic-Data Rule

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String email, String rawPassword) {
        String normalizedEmail = email.toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }
        String hash = passwordEncoder.encode(rawPassword); // bcrypt — NFR-03; rawPassword never logged or persisted
        User user = new User(normalizedEmail, hash, Role.CUSTOMER, AccountStatus.ACTIVE, SEED_AVAILABLE_CASH);
        return userRepository.save(user);
    }

    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new NoSuchElementException("User not found: " + email));
    }
}
