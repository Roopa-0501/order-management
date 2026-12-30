package com.roopa.order_management.service;

import com.roopa.order_management.dto.OrderRequest;
import com.roopa.order_management.dto.OrderResponse;

import com.roopa.order_management.entity.Order;
import com.roopa.order_management.entity.User;

import com.roopa.order_management.repository.OrderRepository;
import com.roopa.order_management.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Create
    public OrderResponse createOrder(
            OrderRequest request,
            String username) {

        User user = userRepository.findByName(username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        Order order = new Order();

        order.setProductName(request.productName());
        order.setQuantity(request.quantity());
        order.setUser(user);

        return convertToResponse(orderRepository.save(order));
    }

    // Read all orders belonging to the logged-in user
    public List<OrderResponse> getAllOrders(String username) {

        return orderRepository
                .findAllByUser_NameOrderByIdAsc(username)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Read a specific order
    public OrderResponse getOrderById(Long id, String username) {

        Order order = orderRepository
                .findByIdAndUser_Name(id, username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        return convertToResponse(order);
    }

    // Update
    public OrderResponse updateOrder(
            Long id,
            OrderRequest request,
            String username) {

        Order order = orderRepository
                .findByIdAndUser_Name(id, username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        order.setProductName(request.productName());
        order.setQuantity(request.quantity());

        return convertToResponse(orderRepository.save(order));
    }

    // Delete
    public void deleteOrder(Long id, String username) {

        Order order = orderRepository
                .findByIdAndUser_Name(id, username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));

        orderRepository.delete(order);
    }

    private OrderResponse convertToResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getProductName(),
                order.getQuantity()
        );
    }
}