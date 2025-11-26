package com.example.authdemo.controller;

import com.example.authdemo.dto.LoginRequest;
import com.example.authdemo.dto.SignupRequest;
import com.example.authdemo.security.JwtUtil;
import com.example.authdemo.service.AuthService;
import com.example.authdemo.service.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Allow requests from React Native
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    // -------------------- SIGNUP --------------------
    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> registerUser(@Validated @RequestBody SignupRequest request) {
        Map<String, String> response = new HashMap<>();
        try {
            String message = authService.registerUser(request);
            response.put("message", message != null ? message : "Signup successful!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", e.getMessage() != null ? e.getMessage() : "Signup failed");
            return ResponseEntity.status(400).body(response);
        }
    }

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@Validated @RequestBody LoginRequest request) {
        Map<String, String> response = authService.loginUser(request);

        if ("ALREADY_LOGGED_IN".equals(response.get("message"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response); // 409
        }

        if (response.get("token") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response); // 401
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(name = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing Authorization header"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token"));
        }

        String jti = jwtUtil.getJti(token);
        long expMillis = jwtUtil.getExpiration(token).getTime();
        tokenBlacklistService.blacklist(jti, expMillis);

        return ResponseEntity.ok(Map.of("ok", true));
    }






    // -------------------- PROTECTED PROFILE --------------------
    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> getProfile() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is a protected profile endpoint!");
        return ResponseEntity.ok(response);
    }
}
