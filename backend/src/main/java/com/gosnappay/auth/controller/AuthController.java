package com.gosnappay.auth.controller;

import com.gosnappay.auth.UserService;
import com.gosnappay.auth.dto.AuthRequest;
import com.gosnappay.auth.dto.LoginResponse;
import com.gosnappay.auth.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService goSnapPayUserService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest){
        try {
            return ResponseEntity.ok(goSnapPayUserService.register(registerRequest));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed");
        }
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(
            @RequestBody AuthRequest request
    ) {
        return ResponseEntity.ok(goSnapPayUserService.login(request));
    }
}
