package com.roopa.order_management.dto;

public record OrderResponse(
        Long id,
        String productName,
        Integer quantity
) {}