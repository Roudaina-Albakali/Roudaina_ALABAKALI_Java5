package org.example.orderservice.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.service.IOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST pour la gestion des commandes.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

private final IOrderService orderService;

    @Autowired
public OrderController(IOrderService orderService) {
    this.orderService = orderService;
}

    /*
     * CRUD
     */

    // CREATE : créer une nouvelle commande
    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@RequestBody OrderDTO orderDTO) {
        // Créer la commande via le service
        OrderDTO createdOrder = orderService.createOrder(orderDTO);

        // Initialiser la liste des lignes si nécessaire
        if (createdOrder.getOrderLines() == null) {
            createdOrder.setOrderLines(new ArrayList<>());
        }

        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    // READ : récupérer toutes les commandes
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        List<OrderDTO> orders = orderService.getAllOrders();
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    // READ : récupérer une commande par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    // UPDATE : mettre à jour une commande
    @PutMapping("/{id}")
    public ResponseEntity<OrderDTO> updateOrder(@PathVariable Long id,
                                                @RequestBody OrderDTO orderDTO) {
        OrderDTO updatedOrder = orderService.updateOrder(id, orderDTO);
        return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
    }

    // DELETE : supprimer une commande
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
