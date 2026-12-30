package com.roopa.order_management.dto;

public record AuthResponse(
        String token,
        String tokenType,
        String username
) {}
