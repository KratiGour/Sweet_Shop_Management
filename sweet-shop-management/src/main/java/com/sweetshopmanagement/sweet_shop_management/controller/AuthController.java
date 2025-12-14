package com.sweetshopmanagement.sweet_shop_management.controller;

import com.sweetshopmanagement.sweet_shop_management.dto.AuthRequest;
import com.sweetshopmanagement.sweet_shop_management.dto.AuthResponse;
import com.sweetshopmanagement.sweet_shop_management.model.User;
import com.sweetshopmanagement.sweet_shop_management.service.UserService;
import com.sweetshopmanagement.sweet_shop_management.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        User user = userService.registerUser(request.getEmail(), request.getPassword());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        
        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getRole());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        User user = userService.authenticateUser(request.getEmail(), request.getPassword());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        
        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getRole());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register-admin")
    public ResponseEntity<AuthResponse> registerAdmin(@RequestBody AuthRequest request) {
        User user = userService.registerAdmin(request.getEmail(), request.getPassword());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        
        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getRole());
        return ResponseEntity.ok(response);
    }
}