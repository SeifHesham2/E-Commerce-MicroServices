package com.example.product_service.mappers;

import com.example.product_service.dtos.ProductCreationDTO;
import com.example.product_service.dtos.ProductResponseDTO;
import com.example.product_service.entites.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "createdAt" , ignore = true)
    @Mapping(target = "id" , ignore = true)
    Product toEntity(ProductCreationDTO productCreationDTO);


    ProductResponseDTO  toDTO(Product product);
}
