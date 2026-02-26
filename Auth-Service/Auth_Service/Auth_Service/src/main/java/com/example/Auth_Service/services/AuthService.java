package com.example.Auth_Service.services;

import com.example.Auth_Service.DTOs.*;

public interface AuthService {
    RegisterResponseDTO register(RegisterRequestDTO registerRequestDTO);
    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);
    MeResponseDTO me(String authHeader);
}
