package com.resumeai.controller;

import com.resumeai.dto.AuthResponse;
import com.resumeai.dto.LoginRequest;
import com.resumeai.dto.SignupRequest;
import com.resumeai.model.User;
import com.resumeai.repository.UserRepository;
import com.resumeai.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication controller for signup, login, and user info.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * POST /api/auth/signup
     * Register a new user and return JWT token.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        // Validate input
        if (request.getEmail() == null || request.getPassword() == null
                || request.getFullName() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "All fields are required."));
        }

        if (request.getPassword().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Password must be at least 6 characters."));
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email already registered."));
        }

        // Create user with hashed password
        User user = new User(
                request.getFullName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );
        userRepository.save(user);

        // Generate JWT
        String token = jwtUtil.generateToken(user.getEmail());
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getFullName()));
    }

    /**
     * POST /api/auth/login
     * Authenticate user and return JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // Find user by email
        return userRepository.findByEmail(request.getEmail())
                .map(user -> {
                    // Verify password
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return ResponseEntity.status(401)
                                .body(Map.of("error", "Invalid email or password."));
                    }
                    // Generate JWT
                    String token = jwtUtil.generateToken(user.getEmail());
                    return ResponseEntity.ok(
                            (Object) new AuthResponse(token, user.getEmail(), user.getFullName()));
                })
                .orElse(ResponseEntity.status(401)
                        .body(Map.of("error", "Invalid email or password.")));
    }

    /**
     * GET /api/auth/me
     * Get current authenticated user's info.
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Not authenticated."));
        }
        return ResponseEntity.ok(Map.of(
                "email", user.getEmail(),
                "fullName", user.getFullName()
        ));
    }
}
