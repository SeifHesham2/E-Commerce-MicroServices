package com.example.order_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @PostMapping("/inventory/{productId}/reserve")
    void reserve(@PathVariable UUID productId, @RequestParam int quantity);
}