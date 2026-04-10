package com.placement.controller;

import com.placement.model.User;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String name     = body.get("name");
        String email    = body.get("email");
        String password = body.get("password");
        String roleStr  = body.get("role");

        if (name == null || name.isBlank())     return ResponseEntity.badRequest().body(Map.of("error", "Name is required"));
        if (email == null || email.isBlank())   return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
        if (password == null || password.length() < 6) return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 6 characters"));
        if (roleStr == null || roleStr.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "Role is required"));

        User.Role role;
        try {
            role = User.Role.valueOf(roleStr.toLowerCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid role: " + roleStr));
        }

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        User saved = userRepository.save(user);
        return ResponseEntity.ok(Map.of(
            "message", "Registration successful",
            "id",      saved.getId(),
            "name",    saved.getName(),
            "email",   saved.getEmail(),
            "role",    saved.getRole(),
            "status",  saved.getStatus()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required"));
        }

        Optional<User> userOpt = userRepository.findByEmail(email.trim().toLowerCase());
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
        }

        User user = userOpt.get();
        if (!"Active".equals(user.getStatus())) {
            return ResponseEntity.status(403).body(Map.of("error", "Account is inactive. Contact admin."));
        }

        return ResponseEntity.ok(Map.of(
            "id",     user.getId(),
            "name",   user.getName(),
            "email",  user.getEmail(),
            "role",   user.getRole(),
            "status", user.getStatus()
        ));
    }
}
