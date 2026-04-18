package com.securevote.mvp.service;

import com.securevote.mvp.model.Role;
import com.securevote.mvp.model.User;
import com.securevote.mvp.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    public List<User> allUsers() {
        return userRepository.findAll();
    }

    public User createUser(String fullName, String username, String email, String password, Role role, String actor) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        User saved = userRepository.save(user);
        auditService.log(actor, "USER_CREATED", "Created user " + username + " with role " + role);
        return saved;
    }

    public void toggleUser(Long id, String actor) {
        User user = userRepository.findById(id).orElseThrow();
        user.setActive(!user.isActive());
        userRepository.save(user);
        auditService.log(actor, "USER_STATUS_CHANGED", "User " + user.getUsername() + " active=" + user.isActive());
    }
}
