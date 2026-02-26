package com.example.inventory.servcies;

import com.example.inventory.entites.Inventory;

import java.util.UUID;

public interface InventoryService {
    public int getQuantity(UUID productId);
    public Inventory updateQuantity(UUID productId,int newQuantity);
    public void deleteProduct(UUID productId);
    public void reserve(UUID productId, int quantity);
}
