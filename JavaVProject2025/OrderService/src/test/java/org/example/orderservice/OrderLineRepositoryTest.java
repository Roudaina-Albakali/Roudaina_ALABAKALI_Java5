package org.example.orderservice;

import java.time.LocalDateTime;
import java.util.List;

import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.repository.OrderLineRepository;
import org.example.orderservice.repository.OrderRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Tests JPA pour OrderLineRepository.
 *
 * Ici on teste la couche d'accès aux données (Repository) pour les lignes de commande :
 *  - sauvegarde
 *  - recherche par commande
 *  - suppression
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
public class OrderLineRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineRepository orderLineRepository;

    /**
     * Méthode utilitaire pour construire une commande.
     */
    private Order buildOrder() {
        return Order.builder()
                .clientId(10L)
                .orderDate(LocalDateTime.now().withNano(0))
                .status("NEW")
                .totalAmount(100.0)
                .build();
    }

    /**
     * Méthode utilitaire pour construire une ligne de commande liée à une commande.
     */
    private OrderLine buildOrderLine(Order order, Long productId, int quantity, double unitPrice) {
        return OrderLine.builder()
                .order(order)
                .productId(productId)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .build();
    }

    @Test
    @DisplayName("save() doit persister une ligne de commande et la lier à une commande")
    void save_shouldPersistOrderLine() {
        // GIVEN : une commande persistée
        Order order = orderRepository.save(buildOrder());

        // ET une ligne associée
        OrderLine line = buildOrderLine(order, 5L, 3, 9.99);

        // WHEN
        OrderLine saved = orderLineRepository.save(line);

        // THEN
        assertNotNull(saved.getId(), "L'id de la ligne doit être généré");
        assertNotNull(saved.getOrder(), "La ligne doit être liée à une commande");
        assertEquals(order.getId(), saved.getOrder().getId());
        assertEquals(5L, saved.getProductId());
        assertEquals(3, saved.getQuantity());
        assertEquals(9.99, saved.getUnitPrice());
    }

    @Test
    @DisplayName("findByOrder() doit retourner toutes les lignes d'une commande")
    void findByOrder_shouldReturnLinesForOrder() {
        // GIVEN : une commande et deux lignes
        Order order = orderRepository.save(buildOrder());
        OrderLine line1 = orderLineRepository.save(buildOrderLine(order, 5L, 2, 10.0));
        OrderLine line2 = orderLineRepository.save(buildOrderLine(order, 6L, 1, 80.0));

        // WHEN
        List<OrderLine> lines = orderLineRepository.findByOrder(order);

        // THEN
        assertEquals(2, lines.size());
        assertTrue(
                lines.stream().anyMatch(l -> l.getId().equals(line1.getId())),
                "La première ligne doit être présente"
        );
        assertTrue(
                lines.stream().anyMatch(l -> l.getId().equals(line2.getId())),
                "La deuxième ligne doit être présente"
        );
    }

    @Test
    @DisplayName("delete() doit supprimer une ligne de commande")
    void delete_shouldRemoveOrderLine() {
        // GIVEN
        Order order = orderRepository.save(buildOrder());
        OrderLine line = orderLineRepository.save(buildOrderLine(order, 5L, 2, 10.0));
        Long lineId = line.getId();

        // WHEN
        orderLineRepository.delete(line);
        boolean exists = orderLineRepository.findById(lineId).isPresent();

        // THEN
        assertFalse(exists, "La ligne doit être supprimée");
    }
}
