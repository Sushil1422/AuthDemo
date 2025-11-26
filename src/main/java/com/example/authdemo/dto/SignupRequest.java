package com.example.authdemo.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String fullName;
    private String email;
    private String password;
    private String confirmPassword;
    private String role; // frontend sends role as string
}
