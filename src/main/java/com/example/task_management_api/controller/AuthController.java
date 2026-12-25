
package com.example.task_management_api.controller;

import com.example.task_management_api.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        String token = authService.login(
                request.username(),
                request.password()
        );

        return ResponseEntity.ok(
                new LoginResponse(token, "Bearer", 900)
        );
    }

    public record LoginRequest(String username, String password) {}

    public record LoginResponse(
            String accessToken,
            String tokenType,
            long expiresIn
    ) {}
}
