package com.example.order_service.services;

import com.example.order_service.clients.InventoryClient;
import com.example.order_service.dtos.*;
import com.example.order_service.entites.Order;
import com.example.order_service.entites.OrderItem;
import com.example.order_service.enums.OrderStatus;
import com.example.order_service.exceptions.BadRequestException;
import com.example.order_service.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderServiceImpl(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(UUID userId, PlaceOrderRequestDTO request) {

        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING);


        for (OrderItemRequestDTO itemDto : request.getItems()) {

            try {
                inventoryClient.reserve(itemDto.getProductId(), itemDto.getQuantity());
            } catch (Exception ex) {
                order.setStatus(OrderStatus.FAILED);
                Order savedFailed = orderRepository.save(order);
                return toDTO(savedFailed);
            }

            OrderItem item = new OrderItem();
            item.setProductId(itemDto.getProductId());
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(BigDecimal.ZERO);
            order.addItem(item);
        }

        order.setStatus(OrderStatus.CONFIRMED);
        Order saved = orderRepository.save(order);
        return toDTO(saved);
    }

    @Override
    public List<OrderResponseDTO> getMyOrders(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private OrderResponseDTO toDTO(Order order) {
        List<OrderItemResponseDTO> items = order.getItems().stream()
                .map(i -> new OrderItemResponseDTO(
                        i.getProductId().toString(),
                        i.getQuantity(),
                        i.getPrice().toPlainString()
                ))
                .toList();

        String createdAt = order.getCreatedAt() == null ? null : order.getCreatedAt().toString();

        return new OrderResponseDTO(
                order.getId() == null ? null : order.getId().toString(),
                order.getStatus().name(),
                createdAt,
                items
        );
    }
}