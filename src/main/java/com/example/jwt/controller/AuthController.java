package com.example.jwt.controller;

import com.example.jwt.dto.LoginRequest;
import com.example.jwt.security.JwtUtil;
import com.example.jwt.security.TokenBlacklistService;
import com.example.jwt.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import java.util.Map;

@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthController(AuthService authService, JwtUtil jwtUtil, TokenBlacklistService tokenBlacklistService) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    // 1) Login API
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        boolean ok = authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
        if (!ok) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }

        String token = jwtUtil.generateToken(loginRequest.getUsername());
        return ResponseEntity.ok(Map.of("token", token));
    }

    // 2) Protected Route
    @GetMapping("/protected")
    public ResponseEntity<?> protectedRoute(Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(Map.of(
                "message", "Access granted to protected route",
                "username", username
        ));
    }

    // 3) Logout (recommended): invalidate token via server-side blacklist
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Missing Authorization: Bearer <token> header"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired token"));
        }

        String jti = jwtUtil.extractJti(token);
        tokenBlacklistService.blacklist(jti, jwtUtil.extractExpiration(token));
        return ResponseEntity.ok(Map.of("message", "Logged out. Token invalidated."));
    }
}
