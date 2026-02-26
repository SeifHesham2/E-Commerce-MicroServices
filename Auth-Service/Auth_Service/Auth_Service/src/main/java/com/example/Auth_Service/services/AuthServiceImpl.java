package com.example.Auth_Service.services;

import com.example.Auth_Service.DTOs.*;
import com.example.Auth_Service.entites.User;
import com.example.Auth_Service.enums.Role;
import com.example.Auth_Service.exceptions.EmailAlreadyExistsException;
import com.example.Auth_Service.exceptions.UnauthorizedException;
import com.example.Auth_Service.mappers.UserMapper;
import com.example.Auth_Service.repositores.UserRepository;
import com.example.Auth_Service.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public RegisterResponseDTO register(RegisterRequestDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        User user = userMapper.toEntity(dto);
        user.setRole(Role.USER);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        User saved = userRepository.saveAndFlush(user);
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        User user = userRepository.findByEmail(loginRequestDTO.getEmail()).orElseThrow(() -> new UnauthorizedException("invalid email or password"));
        if (!passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPasswordHash()))
            throw new UnauthorizedException("invalid email or password");
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new LoginResponseDTO(token);
    }

    @Override
    public MeResponseDTO me(String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring("Bearer ".length());

        if (!jwtService.isTokenValid(token)) {
            throw new UnauthorizedException("Invalid or expired token");
        }

        String email = jwtService.extractEmail(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        String createdAt = user.getCreatedAt() == null ? null : user.getCreatedAt().toString();

      return userMapper.toMeResponse(user);
    }

}