package com.rmg.incident_management.service;

import com.rmg.incident_management.dto.RegisterRequest;
import com.rmg.incident_management.dto.ResetPasswordRequest;
import com.rmg.incident_management.dto.UserResponse;
import com.rmg.incident_management.entity.User;
import com.rmg.incident_management.exception.DuplicateResourceException;
import com.rmg.incident_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        if (userRepository.existsByPhone(req.phone())) {
            throw new DuplicateResourceException("Phone number is already registered");
        }

        User user = User.builder()
                .name(req.name().trim())
                .email(email)
                .phone(req.phone())
                .address(req.address())
                .pincode(req.pincode())
                .city(req.city())
                .state(req.state())
                .country(req.country())
                .password(passwordEncoder.encode(req.password()))
                .build();

        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getPhone(),
                saved.getAddress(), saved.getPincode(), saved.getCity(), saved.getState(), saved.getCountry());
    }

    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return user;
    }

    public UserResponse getByEmail(String email) {
        User u = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toResponse(u);
    }

    public UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getAddress(), u.getPincode(), u.getCity(), u.getState(), u.getCountry());
    }

    public void createResetToken(String email) {
        userRepository.findByEmail(email.trim().toLowerCase()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);
            // Demo only: a real system would email this
            log.info("PASSWORD RESET TOKEN for {}: {}", user.getEmail(), token);
        });
        // no error if the email doesn't exist, so nobody can discover which emails are registered
    }

    public void resetPassword(ResetPasswordRequest req) {
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        User user = userRepository.findByResetToken(req.token())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired reset token");
        }
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
