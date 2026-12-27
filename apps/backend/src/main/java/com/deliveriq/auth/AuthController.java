package com.deliveriq.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(String email, String password, String tenantId) {}

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }
        // Production deployment must verify password_hash against ops_users and sign a real JWT.
        return Map.of(
                "token", "dev-session-" + UUID.randomUUID(),
                "tenantId", req.tenantId() != null ? req.tenantId() : "default",
                "email", req.email(),
                "role", "OPERATOR"
        );
    }
}
