package com.example.Auth_Service.mappers;

import com.example.Auth_Service.DTOs.LoginResponseDTO;
import com.example.Auth_Service.DTOs.MeResponseDTO;
import com.example.Auth_Service.DTOs.RegisterRequestDTO;
import com.example.Auth_Service.DTOs.RegisterResponseDTO;
import com.example.Auth_Service.entites.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(RegisterRequestDTO dto);

    RegisterResponseDTO toDto(User user);

    MeResponseDTO toMeResponse(User user);
}
