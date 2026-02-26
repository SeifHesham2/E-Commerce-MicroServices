package com.example.inventory.controllers;

import com.example.inventory.servcies.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}/quantity")
    public ResponseEntity<Integer> getQuantity(@PathVariable UUID productId) {
        int quantity = inventoryService.getQuantity(productId);
        return ResponseEntity.ok(quantity);
    }


    @PutMapping("/{productId}")
    public ResponseEntity<Void> updateQuantity(
            @PathVariable UUID productId,
            @RequestParam int quantity) {

        inventoryService.updateQuantity(productId, quantity);
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteInventory(@PathVariable UUID productId) {
        inventoryService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{productId}")
    public ResponseEntity<Void> createInventory(
            @PathVariable UUID productId,
            @RequestParam int quantity) {

        inventoryService.updateQuantity(productId, quantity);
        return ResponseEntity.status(201).build();
    }
    @PostMapping("/{productId}/reserve")
    public ResponseEntity<Void> reserve(
            @PathVariable UUID productId,
            @RequestParam int quantity) {

        inventoryService.reserve(productId, quantity);
        return ResponseEntity.ok().build();
    }
}
