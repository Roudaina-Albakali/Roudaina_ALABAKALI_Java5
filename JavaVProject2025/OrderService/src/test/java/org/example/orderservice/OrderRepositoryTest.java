package org.example.orderservice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.orderservice.entity.Order;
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
 * Tests JPA pour OrderRepository.
 *
 * Ici on teste la couche d'accès aux données (Repository) :
 *  - Spring démarre une BD en mémoire (H2)
 *  - on vérifie que les méthodes basiques fonctionnent :
 *      save, findById, findAll, delete.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
public class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Méthode utilitaire pour construire une commande.
     */
    private Order buildOrder() {
        return Order.builder()
                .clientId(10L)
                .orderDate(LocalDateTime.now().withNano(0)) // on évite les problèmes de nanosecondes
                .status("NEW")
                .totalAmount(100.0)
                .build();
    }

    @Test
    @DisplayName("save() doit persister une commande et lui donner un id")
    void save_shouldPersistOrder() {
        // GIVEN
        Order order = buildOrder();

        // WHEN
        Order saved = orderRepository.save(order);

        // THEN
        assertNotNull(saved.getId(), "L'id de la commande doit être généré");
        assertEquals(order.getClientId(), saved.getClientId());
        assertEquals(order.getStatus(), saved.getStatus());
        assertEquals(order.getTotalAmount(), saved.getTotalAmount());
    }

    @Test
    @DisplayName("findById() doit retrouver une commande existante")
    void findById_shouldReturnOrder() {
        // GIVEN
        Order saved = orderRepository.save(buildOrder());
        Long id = saved.getId();

        // WHEN
        Optional<Order> result = orderRepository.findById(id);

        // THEN
        assertTrue(result.isPresent(), "La commande doit être trouvée");
        assertEquals(id, result.get().getId());
    }

    @Test
    @DisplayName("findAll() doit retourner toutes les commandes")
    void findAll_shouldReturnAllOrders() {
        // GIVEN
        orderRepository.save(buildOrder());
        orderRepository.save(buildOrder());

        // WHEN
        List<Order> orders = orderRepository.findAll();

        // THEN
        assertEquals(2, orders.size());
    }

    @Test
    @DisplayName("delete() doit supprimer une commande")
    void delete_shouldRemoveOrder() {
        // GIVEN
        Order saved = orderRepository.save(buildOrder());
        Long id = saved.getId();

        // WHEN
        orderRepository.delete(saved);
        Optional<Order> result = orderRepository.findById(id);

        // THEN
        assertFalse(result.isPresent(), "La commande doit être supprimée");
    }
}
