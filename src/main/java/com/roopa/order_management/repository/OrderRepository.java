package com.roopa.order_management.repository;

import com.roopa.order_management.entity.Order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByUser_NameOrderByIdAsc(String name);

    Optional<Order> findByIdAndUser_Name(Long id, String name);

    boolean existsByIdAndUser_Name(Long id, String name);
}