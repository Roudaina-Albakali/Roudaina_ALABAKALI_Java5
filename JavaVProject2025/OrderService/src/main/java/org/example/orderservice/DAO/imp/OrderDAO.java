package org.example.orderservice.DAO.imp;

import java.util.List;

import org.example.orderservice.DAO.IOrderDAO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


@Component
public class OrderDAO implements IOrderDAO {

    private final OrderRepository orderRepository;

    @Autowired
    public OrderDAO(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    //Sauvegarde ou met à jour une commande.
    @Override
    public Order save(Order order) {
        return orderRepository.save(order);
    }

   // supprime une commande 
    @Override
    public void delete(Order order) {
        orderRepository.delete(order);
    }

     //Recherche une commande par son identifiant
     //Renvoie une erreur 404 si la commande n'existe pas
    @Override
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> 
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Order not found with id " + id));
    }

    // Récupère la liste complète des commandes
    @Override
    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}
