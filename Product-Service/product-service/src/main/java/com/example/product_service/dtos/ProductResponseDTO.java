package com.example.product_service.dtos;



import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductResponseDTO  implements Serializable {
    private static final long serialVersionUID = 2L;
    private  String name;
    private String description;
    private BigDecimal price;
    LocalDateTime createdAt;

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
