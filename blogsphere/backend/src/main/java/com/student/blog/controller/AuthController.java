package com.student.blog.controller;

import com.student.blog.model.AuthToken;
import com.student.blog.service.AuthService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        AuthToken token = authService.register(body.get("name"), body.get("email"), body.get("password"));
        return Map.of("token", token.getTokenValue(), "user", Map.of("id", token.getUser().getId(), "name", token.getUser().getName(), "email", token.getUser().getEmail()));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        AuthToken token = authService.login(body.get("email"), body.get("password"));
        return Map.of("token", token.getTokenValue(), "user", Map.of("id", token.getUser().getId(), "name", token.getUser().getName(), "email", token.getUser().getEmail()));
    }

    @GetMapping("/me")
    public Map<String, Object> me(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        var user = authService.findUserByToken(token).orElseThrow(() -> new RuntimeException("Unauthorized"));
        return Map.of("id", user.getId(), "name", user.getName(), "email", user.getEmail(), "role", user.getRole());
    }
}
