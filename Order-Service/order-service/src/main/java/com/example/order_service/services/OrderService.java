package com.example.order_service.services;

import com.example.order_service.dtos.OrderResponseDTO;
import com.example.order_service.dtos.PlaceOrderRequestDTO;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponseDTO placeOrder(UUID userId, PlaceOrderRequestDTO request);
    List<OrderResponseDTO> getMyOrders(UUID userId);
}