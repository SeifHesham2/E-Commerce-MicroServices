package com.example.order_service.dtos;

public class OrderItemResponseDTO {
    private String productId;
    private int quantity;
    private String price;

    public OrderItemResponseDTO(String productId, int quantity, String price) {
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public String getPrice() { return price; }
}