package com.example.authdemo.controller;

import com.example.authdemo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

public class LogOutController {
    private AuthService authService;
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logoutUser(@RequestParam String email) {
        Map<String, String> response = new HashMap<>();
        String message = authService.logoutUser(email);
        response.put("message", message);
        return ResponseEntity.ok(response);
    }
}
