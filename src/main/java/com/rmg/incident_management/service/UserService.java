package com.rmg.incident_management.service;

import com.rmg.incident_management.dto.user.RegisterRequest;
import com.rmg.incident_management.dto.user.ResetPasswordRequest;
import com.rmg.incident_management.dto.user.UserResponse;
import com.rmg.incident_management.entity.User;
import com.rmg.incident_management.exception.DuplicateResourceException;
import com.rmg.incident_management.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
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
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        String phone = req.phone().trim();
        if (userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Phone number is already registered");
        }

        User user = User.builder()
                .name(req.name().trim())
                .email(email)
                .phone(phone)
                .address(req.address().trim())
                .pincode(req.pincode().trim())
                .city(req.city().trim())
                .state(req.state() == null ? null : req.state().trim())
                .country(req.country().trim())
                .password(passwordEncoder.encode(req.password()))
                .build();

        try {
            User saved = userRepository.saveAndFlush(user);
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "Email or phone number is already registered"
            );
        }
    }

    @Transactional(readOnly = true)
    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        User u = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toResponse(u);
    }

    public UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getAddress(), u.getPincode(), u.getCity(), u.getState(), u.getCountry());
    }

    @Transactional
    public void createResetToken(String email) {
        userRepository.findByEmail(email.trim().toLowerCase()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            emailService.sendResetEmail(user.getEmail(), token);
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(5));
            userRepository.save(user);
            // Demo only:  log.info("PASSWORD RESET TOKEN for {}: {}", user.getEmail(), token);
        });
        // no error if the email doesn't exist, so nobody can discover which emails are registered
        //implemenation required for email that doesn't exist
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {

        String token = req.token().trim();

        if (!req.newPassword().equals(req.confirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match"
            );
        }

        User user = userRepository.findByResetToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid or expired reset token"));

        if (user.getResetTokenExpiry() == null ||
                !user.getResetTokenExpiry().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid or expired reset token"
            );
        }

        user.setPassword(passwordEncoder.encode(req.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
