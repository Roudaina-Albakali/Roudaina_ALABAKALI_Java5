package org.example.orderservice.DAO.imp;

import java.util.List;
import java.util.Optional;

import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.repository.OrderLineRepository;
import org.springframework.stereotype.Component;
import org.example.orderservice.DAO.IOrderLineDAO;
@Component
public class OrderLineDAO implements IOrderLineDAO {

    private final OrderLineRepository orderLineRepository;

    public OrderLineDAO(OrderLineRepository orderLineRepository) {
        this.orderLineRepository = orderLineRepository;
    }

    @Override
    public OrderLine save(OrderLine line) {
        return orderLineRepository.save(line);
    }

    @Override
    public Optional<OrderLine> findById(Long id) {
        return orderLineRepository.findById(id);
    }

    @Override
    public List<OrderLine> findByOrder(Order order) {
        return orderLineRepository.findByOrder(order);
    }

    @Override
    public List<OrderLine> findAll() {
        return orderLineRepository.findAll();
    }

    @Override
    public void delete(OrderLine line) {
        orderLineRepository.delete(line);
    }
}
