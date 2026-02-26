package com.example.product_service.services;

import com.example.product_service.dtos.ProductCreationDTO;
import com.example.product_service.dtos.ProductResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    List<ProductResponseDTO> getAll();
    ProductResponseDTO getById(UUID id);
    ProductResponseDTO create(ProductCreationDTO dto);
    ProductResponseDTO update(UUID id, ProductCreationDTO dto);
    void delete(UUID id);
}