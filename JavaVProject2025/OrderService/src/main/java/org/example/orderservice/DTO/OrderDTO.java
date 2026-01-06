package org.example.orderservice.DTO;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO représentant une commande.
 * Utilisé pour exposer une commande via l'API.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id;

    private Long clientId;

    /** Date et heure de la commande */
    private LocalDateTime orderDate;

    //Statut de la commande 
    private String status;

    // Montant total de la commande 
    private double totalAmount;

    // Liste des lignes de commande associées */
    private List<OrderLineDTO> orderLines;
}
