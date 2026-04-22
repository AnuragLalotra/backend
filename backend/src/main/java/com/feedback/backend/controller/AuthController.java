package com.feedback.backend.controller;

import com.feedback.backend.model.User;
import com.feedback.backend.repository.UserRepository;
import com.feedback.backend.config.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // =========================
    // ✅ REGISTER
    // =========================
    @PostMapping("/register")
    public Map<String, String> register(@RequestBody User user) {

        // check if username already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        userRepository.save(user);

        return Map.of("message", "User registered successfully");
    }

    // =========================
    // ✅ LOGIN (USERNAME OR EMAIL)
    // =========================
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> data) {

        String input = data.get("username"); // username OR email
        String password = data.get("password");

        // 🔥 find user by username OR email
        User user = userRepository.findByUsername(input)
                .orElse(userRepository.findByEmail(input)
                        .orElseThrow(() -> new RuntimeException("User not found")));

        // 🔐 check password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 🎟️ generate JWT token
        String token = jwtUtil.generateToken(user.getUsername());

        return Map.of(
                "token", token,
                "username", user.getUsername()
        );
    }
}