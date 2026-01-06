package org.example.orderservice.DAO;

import java.util.List;

import org.example.orderservice.entity.Order;

/**
 * DAO pour accéder aux commandes.
 */
public interface IOrderDAO {

    
    Order save(Order order);

    Order findById(Long id);

    List<Order> findAll();

    void delete(Order order);
}
