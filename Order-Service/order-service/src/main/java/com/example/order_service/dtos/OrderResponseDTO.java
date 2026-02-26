package com.example.order_service.dtos;

import java.util.List;

public class OrderResponseDTO {
    private String orderId;
    private String status;
    private String createdAt;
    private List<OrderItemResponseDTO> items;

    public OrderResponseDTO(String orderId, String status, String createdAt, List<OrderItemResponseDTO> items) {
        this.orderId = orderId;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
    }

    public String getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public List<OrderItemResponseDTO> getItems() { return items; }
}