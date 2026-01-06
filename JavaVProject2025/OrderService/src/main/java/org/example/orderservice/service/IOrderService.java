package org.example.orderservice.service;

import java.util.List;

import org.example.orderservice.DTO.OrderDTO;


public interface IOrderService {

    OrderDTO createOrder(OrderDTO orderDTO);

    
    List<OrderDTO> getAllOrders();

    OrderDTO getOrderById(Long id);

    
    OrderDTO updateOrder(Long id, OrderDTO orderDTO);

    void deleteOrder(Long id);
}
