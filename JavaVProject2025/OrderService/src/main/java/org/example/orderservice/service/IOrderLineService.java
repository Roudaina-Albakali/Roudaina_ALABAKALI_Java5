package org.example.orderservice.service;

import org.example.orderservice.DTO.OrderLineDTO;

/**
 * Service pour la gestion des lignes de commande.
 */
public interface IOrderLineService {

    /**
     * Ajoute une ligne de commande à une commande existante.
     */
    OrderLineDTO addOrderLine(Long orderId, OrderLineDTO orderLineDTO);

    /**
     * Récupère une ligne de commande pour une commande et une ligne donnée.
     */
    OrderLineDTO getOrderLine(Long orderId, Long orderLineId);

    /**
     * Supprime une ligne de commande pour une commande et une ligne donnée.
     */
    void deleteOrderLine(Long orderId, Long orderLineId);
}
