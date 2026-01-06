package org.example.orderservice.controller;

import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.service.imp.OrderLineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST pour la gestion des lignes de commande.
 */
@RestController
@RequestMapping("/api/orders/{orderId}/lines")
public class OrderLineController {

    private final OrderLineService orderLineService;

    public OrderLineController(OrderLineService orderLineService) {
        this.orderLineService = orderLineService;
    }

    // CREATE : ajouter une ligne de commande à une commande
    @PostMapping
    public ResponseEntity<OrderLineDTO> addOrderLine(@PathVariable Long orderId,
                                                     @RequestBody OrderLineDTO orderLineDTO) {

        OrderLineDTO createdOrderLine = orderLineService.addOrderLine(orderId, orderLineDTO);
        return new ResponseEntity<>(createdOrderLine, HttpStatus.CREATED);
    }

    // ... le reste (GET, DELETE) peut rester comme on l’a déjà fait
}
