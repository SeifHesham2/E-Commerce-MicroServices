package com.example.order_service.controllers;

import com.example.order_service.dtos.OrderResponseDTO;
import com.example.order_service.dtos.PlaceOrderRequestDTO;
import com.example.order_service.exceptions.UnauthorizedException;
import com.example.order_service.services.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @Valid @RequestBody PlaceOrderRequestDTO request
    ) {
        UUID userId = parseUserId(userIdHeader);
        return ResponseEntity.ok(orderService.placeOrder(userId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponseDTO>> myOrders(
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader
    ) {
        UUID userId = parseUserId(userIdHeader);
        return ResponseEntity.ok(orderService.getMyOrders(userId));
    }

    private UUID parseUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new UnauthorizedException("Missing X-User-Id header");
        }
        return UUID.fromString(userIdHeader);
    }
}