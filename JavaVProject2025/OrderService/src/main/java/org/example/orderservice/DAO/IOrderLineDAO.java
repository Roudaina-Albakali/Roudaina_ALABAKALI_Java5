package org.example.orderservice.DAO;

import java.util.List;
import java.util.Optional;

import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;

/**
 * DAO pour l'accès aux lignes de commande.
 */
public interface IOrderLineDAO {

    OrderLine save(OrderLine line);

    Optional<OrderLine> findById(Long id);

    List<OrderLine> findByOrder(Order order);

    List<OrderLine> findAll();

    void delete(OrderLine line);
}
 