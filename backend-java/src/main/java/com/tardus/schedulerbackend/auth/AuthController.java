package com.tardus.schedulerbackend.auth;

import com.tardus.schedulerbackend.auth.dto.AuthResponse;
import com.tardus.schedulerbackend.auth.dto.LoginRequest;
import com.tardus.schedulerbackend.auth.dto.SignupRequest;
import com.tardus.schedulerbackend.auth.dto.PasswordResetRequest;
import com.tardus.schedulerbackend.auth.dto.PasswordResetConfirmRequest;
import com.tardus.schedulerbackend.user.User;
import com.tardus.schedulerbackend.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            // Check if email already exists
            if (userRepository.existsByEmail(signupRequest.getEmail())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Email is already in use!");
                return ResponseEntity.badRequest().body(error);
            }

            // Check if passwords match
            if (!signupRequest.getPassword().equals(signupRequest.getConfirmPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Passwords do not match!");
                return ResponseEntity.badRequest().body(error);
            }

            // Create new user
            User user = new User(
                signupRequest.getFullName(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword())
            );

            User savedUser = userRepository.save(user);

            // Generate JWT token
            String token = jwtUtil.generateToken(savedUser.getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(savedUser.getEmail());

            AuthResponse response = new AuthResponse(
                token,
                refreshToken,
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getEmailVerified()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error occurred during registration: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Update last login
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            // Generate JWT token
            String token = jwtUtil.generateToken(user.getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

            AuthResponse response = new AuthResponse(
                token,
                refreshToken,
                user.getEmail(),
                user.getFullName(),
                user.getEmailVerified()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        SecurityContextHolder.clearContext();
        Map<String, String> response = new HashMap<>();
        response.put("message", "User logged out successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            if (authentication == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = authentication.getName();
            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("email", user.getEmail());
            userInfo.put("fullName", user.getFullName());
            userInfo.put("emailVerified", user.getEmailVerified());
            userInfo.put("createdAt", user.getCreatedAt());
            userInfo.put("lastLogin", user.getLastLogin());

            return ResponseEntity.ok(userInfo);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error retrieving user information: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody PasswordResetRequest request) {
        try {
            // Check if user exists
            if (!userRepository.existsByEmail(request.getEmail())) {
                // Don't reveal if email exists or not for security
                Map<String, String> response = new HashMap<>();
                response.put("message", "If the email exists, a password reset link has been sent.");
                return ResponseEntity.ok(response);
            }

            // In a real application, you would:
            // 1. Generate a secure reset token
            // 2. Store it in database with expiration
            // 3. Send email with reset link
            // For now, we'll just return a success message
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "If the email exists, a password reset link has been sent.");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error processing password reset request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        try {
            // Check if passwords match
            if (!request.getPassword().equals(request.getConfirmPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Passwords do not match!");
                return ResponseEntity.badRequest().body(error);
            }

            // In a real application, you would:
            // 1. Validate the reset token
            // 2. Check if it's not expired
            // 3. Update the user's password
            // For now, we'll simulate this process
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password has been reset successfully. You can now login with your new password.");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error resetting password: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        try {
            // In a real application, you would:
            // 1. Validate the verification token
            // 2. Check if it's not expired
            // 3. Update the user's email verification status
            // For now, we'll simulate this process
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Email verified successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error verifying email: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerificationEmail(@Valid @RequestBody PasswordResetRequest request) {
        try {
            // Check if user exists
            if (!userRepository.existsByEmail(request.getEmail())) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "If the email exists, a verification email has been sent.");
                return ResponseEntity.ok(response);
            }

            // In a real application, you would:
            // 1. Generate a new verification token
            // 2. Send verification email
            // For now, we'll just return a success message
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "If the email exists, a verification email has been sent.");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error sending verification email: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
