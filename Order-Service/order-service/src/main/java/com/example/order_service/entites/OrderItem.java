package com.example.order_service.entites;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, unique = true, columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
    private com.example.order_service.entites.Order order;

    @Column(name = "product_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID productId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    // Snapshot price (دلوقتي هنسيبها ثابتة 0 أو تبعتها من request، وبعدين ناخدها من Product Service)
    @Column(name = "price", nullable = false)
    private BigDecimal price;

    public UUID getId() { return id; }

    public com.example.order_service.entites.Order getOrder() { return order; }
    public void setOrder(com.example.order_service.entites.Order order) { this.order = order; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}