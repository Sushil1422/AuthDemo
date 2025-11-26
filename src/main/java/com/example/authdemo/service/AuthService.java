package com.example.authdemo.service;

import com.example.authdemo.dto.LoginRequest;
import com.example.authdemo.dto.SignupRequest;
import com.example.authdemo.model.Login;
import com.example.authdemo.model.Role;
import com.example.authdemo.model.User;
import com.example.authdemo.repository.LoginRepository;
import com.example.authdemo.repository.UserRepository;
import com.example.authdemo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, String> loginUser(LoginRequest request) {
        Map<String, String> response = new HashMap<>();

        var userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            response.put("message", "Invalid email or password!");
            return response;
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.put("message", "Invalid email or password!");
            return response;
        }

        // ✅ Generate token directly
        String token = jwtUtil.generateToken(user.getEmail(), request.isRememberMe());
        response.put("token",token);
        response.put("role", user.getRole().name());
        response.put("message", "Login Successful!");
        // ✅ Check if already logged in
        Login existingLogin = loginRepository.findByEmail(user.getEmail()).orElse(null);
        if (existingLogin != null && "LOGGED_IN".equals(existingLogin.getStatus())) {
            response.put("message", "ALREADY_LOGGED_IN");
            return response;
        }

        // ✅ Save or update login record
        if (existingLogin == null) {
            existingLogin = new Login();
            existingLogin.setEmail(user.getEmail());
            existingLogin.setRole(user.getRole());
        }

        existingLogin.setLoginTime(LocalDateTime.now());
        existingLogin.setStatus("LOGGED_IN");


        loginRepository.save(existingLogin);

        response.put("token", token);
        response.put("message", "Login successful!");
        return response;
    }

    // ✅ Logout doesn’t modify DB — client just deletes the token
    public String logoutUser(String token) {
        jwtUtil.invalidateToken(token);
        return "Logout Successful!";
    }

    public String registerUser(SignupRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return "Passwords do not match!";
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return "Email already registered!";
        }

        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (Exception e) {
            return "Invalid role! Allowed roles: USER, DRIVER, OWNER";
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        userRepository.save(user);
        return "User registered successfully!";
    }
}
