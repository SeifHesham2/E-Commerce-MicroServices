package com.example.Auth_Service.controllers;

import com.example.Auth_Service.DTOs.*;
import com.example.Auth_Service.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> register(@Valid @RequestBody RegisterRequestDTO dto) {
        RegisterResponseDTO res = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> register(@Valid @RequestBody LoginRequestDTO dto) {
        LoginResponseDTO res = authService.login(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponseDTO> me(@RequestHeader(name="Authorization", required=false) String authHeader) {
        return ResponseEntity.ok(authService.me(authHeader));
    }

}