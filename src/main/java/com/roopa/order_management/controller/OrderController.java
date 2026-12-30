package com.roopa.order_management.controller;

import com.roopa.order_management.dto.OrderRequest;
import com.roopa.order_management.dto.OrderResponse;
import com.roopa.order_management.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal UserDetails user) {

        return orderService.createOrder(
                request,
                user.getUsername()
        );
    }

    // Read all
    @GetMapping
    public List<OrderResponse> getAllOrders(
            @AuthenticationPrincipal UserDetails user) {

        return orderService.getAllOrders(user.getUsername());
    }

    // Read specific order
    @GetMapping("/{id}")
    public OrderResponse getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {

        return orderService.getOrderById(
                id,
                user.getUsername()
        );
    }

    // Update
    @PutMapping("/{id}")
    public OrderResponse updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal UserDetails user) {

        return orderService.updateOrder(
                id,
                request,
                user.getUsername()
        );
    }

    // Delete
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {

        orderService.deleteOrder(
                id,
                user.getUsername()
        );
    }
}