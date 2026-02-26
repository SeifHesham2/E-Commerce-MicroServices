package com.example.inventory.servcies;

import com.example.inventory.entites.Inventory;
import com.example.inventory.repositores.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    @Cacheable(value = "inventory", key = "#productId")
    public int getQuantity(UUID productId) {
        return inventoryRepository.findById(productId)
                .map(Inventory::getQuantity)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", key = "#productId")
    public Inventory updateQuantity(UUID productId, int newQuantity) {
        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        inventory.setQuantity(newQuantity);
        return inventoryRepository.save(inventory);
    }

    @Override
    @CacheEvict(value = "inventory", key = "#productId")
    public void deleteProduct(UUID productId) {
        inventoryRepository.deleteById(productId);
    }

    @Override
    @Transactional
    public void reserve(UUID productId, int quantity) {
        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getQuantity() < quantity) {
            throw new RuntimeException("Not enough stock");
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
    }
}
