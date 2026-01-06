package org.example.orderservice.repository;

import java.util.List;
import java.util.Optional;

import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {

    Optional<OrderLine> findByOrderAndProductId(Order order, Long productId);

    List<OrderLine> findByOrder(Order order);
}
