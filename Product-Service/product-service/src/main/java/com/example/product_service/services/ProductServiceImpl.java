package com.example.product_service.services;

import com.example.product_service.dtos.ProductCreationDTO;
import com.example.product_service.dtos.ProductResponseDTO;
import com.example.product_service.entites.Product;
import com.example.product_service.mappers.ProductMapper;
import com.example.product_service.repositores.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    // Cache list (اختياري بس مفيد)
    @Override
    @Cacheable(value = "products")
    public List<ProductResponseDTO> getAll() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDTO)
                .toList();
    }

    @Override
    @Cacheable(value = "product", key = "#id")
    public ProductResponseDTO getById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return productMapper.toDTO(product);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true) // list cache invalidation
    public ProductResponseDTO create(ProductCreationDTO dto) {
        Product product = productMapper.toEntity(dto);
        Product saved = productRepository.save(product);
        return productMapper.toDTO(saved);
    }

    @Override
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    // أبسط حل: امسح list + أي product cache (ممكن نحسنها بعدين ونخلي product key=#id)
    public ProductResponseDTO update(UUID id, ProductCreationDTO dto) {

        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // عدّل الحقول (غيرهم حسب DTO بتاعك)
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());

        Product saved = productRepository.save(existing);
        return productMapper.toDTO(saved);
    }

    @Override
    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }
}