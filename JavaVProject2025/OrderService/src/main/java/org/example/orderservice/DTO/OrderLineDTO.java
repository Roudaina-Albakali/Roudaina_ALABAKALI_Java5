package org.example.orderservice.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO représentant une ligne de commande.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderLineDTO {

    /** Identifiant de la ligne de commande */
    private Long id;

    /** Identifiant du produit (provenant du microservice Produits) */
    private Long productId;

    /** Quantité commandée */
    private int quantity;

    /** Prix unitaire du produit */
    private double unitPrice;

    /** Identifiant de la commande associée */
    private Long orderId;
}
