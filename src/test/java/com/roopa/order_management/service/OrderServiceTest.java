package com.roopa.order_management.service;

import com.roopa.order_management.dto.OrderRequest;
import com.roopa.order_management.dto.OrderResponse;
import com.roopa.order_management.entity.Order;
import com.roopa.order_management.entity.User;
import com.roopa.order_management.repository.OrderRepository;
import com.roopa.order_management.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrderSuccessfully() {

        // Arrange: Prepare test data
        User user = new User();
        user.setName("roopa");

        OrderRequest request = new OrderRequest("Laptop", 2);

        when(userRepository.findByName("roopa"))
                .thenReturn(Optional.of(user));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Execute the service method
        OrderResponse response =
                orderService.createOrder(request, "roopa");

        // Assert: Verify the response
        assertEquals("Laptop", response.productName());
        assertEquals(2, response.quantity());

        // Verify: Check which order was saved
        ArgumentCaptor<Order> captor =
                ArgumentCaptor.forClass(Order.class);

        verify(orderRepository).save(captor.capture());

        Order savedOrder = captor.getValue();

        assertEquals("Laptop", savedOrder.getProductName());
        assertEquals(2, savedOrder.getQuantity());
        assertEquals("roopa", savedOrder.getUser().getName());

        verify(userRepository).findByName("roopa");
    }

     @Test
     void createOrderFailsWhenUserDoesNotExist() {

        // Arrange
        OrderRequest request = new OrderRequest("Laptop", 2);

        when(userRepository.findByName("unknown"))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(request, "unknown")
        );

        assertEquals(404, exception.getStatusCode().value());

        // Verify
        verify(userRepository).findByName("unknown");
        verify(orderRepository, never()).save(any(Order.class));
     }

     @Test
     void getAllOrdersReturnsOnlyLoggedInUsersOrders() {

        // Arrange
        User user = new User();
        user.setName("roopa");

        Order order1 = new Order();
        order1.setProductName("Laptop");
        order1.setQuantity(2);
        order1.setUser(user);

        Order order2 = new Order();
        order2.setProductName("Mouse");
        order2.setQuantity(1);
        order2.setUser(user);

        when(orderRepository.findAllByUser_NameOrderByIdAsc("roopa"))
                .thenReturn(List.of(order1, order2));

        // Act
        List<OrderResponse> responses =
                orderService.getAllOrders("roopa");

        // Assert
        assertEquals(2, responses.size());

        assertEquals("Laptop", responses.get(0).productName());
        assertEquals(2, responses.get(0).quantity());

        assertEquals("Mouse", responses.get(1).productName());
        assertEquals(1, responses.get(1).quantity());

        // Verify
        verify(orderRepository)
                .findAllByUser_NameOrderByIdAsc("roopa");
     }

     @Test
     void getOrderByIdReturnsOrderForOwner() {
        User user = new User();
        user.setName("roopa");

        Order order = new Order();
        order.setProductName("Laptop");
        order.setQuantity(2);
        order.setUser(user);

        when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
                .thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(1L, "roopa");

        assertEquals("Laptop", response.productName());
        assertEquals(2, response.quantity());

        verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
    }



    @Test
    void getOrderByIdFailsWhenOrderDoesNotExistOrBelongToUser() {
        when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getOrderById(1L, "roopa")
        );

        assertEquals(404, exception.getStatusCode().value());

        verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
     }

     @Test
void updateOrderSuccessfully() {
    User user = new User();
    user.setName("roopa");

    Order existingOrder = new Order();
    existingOrder.setProductName("Laptop");
    existingOrder.setQuantity(2);
    existingOrder.setUser(user);

    OrderRequest request = new OrderRequest("Keyboard", 3);

    when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
            .thenReturn(Optional.of(existingOrder));

    when(orderRepository.save(any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    OrderResponse response =
            orderService.updateOrder(1L, request, "roopa");

    assertEquals("Keyboard", response.productName());
    assertEquals(3, response.quantity());

    verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
    verify(orderRepository).save(existingOrder);
}

@Test
void deleteOrderSuccessfully() {
    User user = new User();
    user.setName("roopa");

    Order order = new Order();

    order.setProductName("Laptop");
    order.setQuantity(2);
    order.setUser(user);

    when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
            .thenReturn(Optional.of(order));

    orderService.deleteOrder(1L, "roopa");

    verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
    verify(orderRepository).delete(order);
}

@Test
void updateOrderFailsWhenOrderDoesNotExistOrBelongToUser() {
    OrderRequest request = new OrderRequest("Keyboard", 3);

    when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
            .thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> orderService.updateOrder(1L, request, "roopa")
    );

    assertEquals(404, exception.getStatusCode().value());

    verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
    verify(orderRepository, never()).save(any(Order.class));
}

@Test
void deleteOrderFailsWhenOrderDoesNotExistOrBelongToUser() {
    when(orderRepository.findByIdAndUser_Name(1L, "roopa"))
            .thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> orderService.deleteOrder(1L, "roopa")
    );

    assertEquals(404, exception.getStatusCode().value());

    verify(orderRepository).findByIdAndUser_Name(1L, "roopa");
    verify(orderRepository, never()).delete(any(Order.class));
}
}
