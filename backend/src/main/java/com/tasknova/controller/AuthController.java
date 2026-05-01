package com.tasknova.controller;

import com.tasknova.dto.AuthResponse;
import com.tasknova.dto.LoginRequest;
import com.tasknova.dto.SignupRequest;
import com.tasknova.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Signup and Login APIs")
public class AuthController {

    private final AuthService authService;

    /** Railway healthcheck endpoint — must be publicly accessible (see SecurityConfig PUBLIC_URLS) */
    @GetMapping("/health")
    @Operation(summary = "Health check endpoint for Railway deployment")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "TaskNova API"));
    }

    @PostMapping("/signup")
    @Operation(summary = "Register a new user")
    public ResponseEntity<String> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

}
