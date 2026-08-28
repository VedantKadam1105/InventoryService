package com.neosoft.inventory_service.service;

import com.neosoft.inventory_service.entity.Inventory;
import com.neosoft.inventory_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    public void processOrderEvent(Long orderId, String productName, Integer quantity) {
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductName(productName);

        if (inventoryOpt.isEmpty()) {
            log.warn("No inventory record found for product='{}' (orderId={}). Skipping stock check.",
                    productName, orderId);
            return;
        }

        Inventory inventory = inventoryOpt.get();

        if (inventory.getAvailableQuantity() >= quantity) {
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);
            inventoryRepository.save(inventory);
            log.info("Stock check PASSED for orderId={}, product='{}'. Deducted {} units, remaining={}",
                    orderId, productName, quantity, inventory.getAvailableQuantity());
        } else {
            log.warn("Stock check FAILED for orderId={}, product='{}'. Requested={}, available={}",
                    orderId, productName, quantity, inventory.getAvailableQuantity());
        }
    }
}