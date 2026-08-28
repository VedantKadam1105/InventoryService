package com.neosoft.inventory_service.service;

public interface InventoryService {

    void processOrderEvent(Long orderId, String productName, Integer quantity);
}