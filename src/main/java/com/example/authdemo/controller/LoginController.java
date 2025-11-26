package com.example.authdemo.controller;

import com.example.authdemo.model.Login;
import com.example.authdemo.repository.LoginRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/logins")
public class LoginController {
    @Autowired
    private LoginRepository loginRepository;

    @GetMapping
    public List<Login> getAllLogins() {
        return loginRepository.findAll();
    }
}
