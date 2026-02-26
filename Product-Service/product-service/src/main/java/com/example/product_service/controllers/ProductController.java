package com.example.product_service.controllers;

import com.example.product_service.dtos.ProductCreationDTO;
import com.example.product_service.dtos.ProductResponseDTO;
import com.example.product_service.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // any authenticated user (gateway will enforce token)
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAll() {
        return ResponseEntity.ok(productService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    // ADMIN only
    @PostMapping
    public ResponseEntity<ProductResponseDTO> create(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @Valid @RequestBody ProductCreationDTO dto
    ) {
        requireAdmin(role);
        ProductResponseDTO saved = productService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ADMIN only
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @PathVariable UUID id,
            @Valid @RequestBody ProductCreationDTO dto
    ) {
        requireAdmin(role);
        return ResponseEntity.ok(productService.update(id, dto));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @PathVariable UUID id
    ) {
        requireAdmin(role);
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void requireAdmin(String role) {
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            throw new ForbiddenException("Admin role required");
        }
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    static class ForbiddenException extends RuntimeException {
        public ForbiddenException(String message) { super(message); }
    }
}