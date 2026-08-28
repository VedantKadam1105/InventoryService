package com.neosoft.inventory_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderCreatedEvent {
    private Long orderId;
    private String customerName;
    private String productName;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String invoiceUrl;
    private LocalDateTime createdAt;
}