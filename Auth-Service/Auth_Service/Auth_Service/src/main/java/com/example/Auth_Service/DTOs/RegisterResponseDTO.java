package com.example.Auth_Service.DTOs;

import com.example.Auth_Service.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public class RegisterResponseDTO {
    private UUID id;
    private String email;
    private Role role;
    private LocalDateTime createdAt;

    public RegisterResponseDTO(UUID id, String email, Role role, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}