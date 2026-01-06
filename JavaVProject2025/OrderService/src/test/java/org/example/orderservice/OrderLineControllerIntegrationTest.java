package org.example.orderservice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.repository.OrderLineRepository;
import org.example.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Tests d’intégration pour OrderLineController.
 *
 * On teste le flux complet :
 *  HTTP → Controller → Service → DAO/Repository → BD (H2 mémoire)
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@Transactional
public class OrderLineControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderLineRepository orderLineRepository;

    // Utilitaire : construire une commande de test
    private Order buildOrder() {
        return Order.builder()
                .clientId(10L)
                .orderDate(LocalDateTime.now())
                .status("NEW")
                .totalAmount(0.0)
                .build();
    }

    /**
     * Scénario :
     *  - créer une commande en BD
     *  - POST /api/orders/{orderId}/lines pour ajouter une ligne
     *  - vérifier que la ligne est bien en BD et liée à la commande
     */
    @Test
    @DisplayName("Créer une ligne de commande via l’API")
    void addOrderLine_shouldPersistLineAndReturn201() throws Exception {
        // 1) Préparer une commande en base
        Order order = orderRepository.save(buildOrder());
        Long orderId = order.getId();

        // 2) Préparer le DTO de requête
        OrderLineDTO dto = OrderLineDTO.builder()
                .productId(5L)
                .quantity(3)
                .unitPrice(10.0)
                .build();

        // 3) Appeler POST /api/orders/{orderId}/lines
        mockMvc.perform(post("/api/orders/{orderId}/lines", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.productId").value(5L))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.unitPrice").value(10.0));

        // 4) Vérifier en BD
        List<OrderLine> lines = orderLineRepository.findByOrder(order);
        assertThat(lines).hasSize(1);

        OrderLine line = lines.get(0);
        assertThat(line.getProductId()).isEqualTo(5L);
        assertThat(line.getQuantity()).isEqualTo(3);
        assertThat(line.getUnitPrice()).isEqualTo(10.0);
        assertThat(line.getOrder().getId()).isEqualTo(orderId);
    }

    /**
     * Scénario :
     *  - créer une commande + ligne directement via les repositories
     *  - GET /api/orders/{orderId}/lines/{lineId}
     *  - vérifier le JSON retourné
     */
    @Test
    @DisplayName("Récupérer une ligne de commande via l’API")
    void getOrderLine_shouldReturnLine() throws Exception {
        // 1) Préparer commande + ligne en BD
        Order order = orderRepository.save(buildOrder());
        OrderLine line = orderLineRepository.save(
                OrderLine.builder()
                        .order(order)
                        .productId(7L)
                        .quantity(2)
                        .unitPrice(20.0)
                        .build()
        );

        Long orderId = order.getId();
        Long lineId = line.getId();

        // 2) GET /api/orders/{orderId}/lines/{lineId}
        mockMvc.perform(get("/api/orders/{orderId}/lines/{lineId}", orderId, lineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(lineId))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.productId").value(7L))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.unitPrice").value(20.0));
    }

    /**
     * Scénario :
     *  - créer une commande + ligne
     *  - DELETE /api/orders/{orderId}/lines/{lineId}
     *  - vérifier que la ligne n’existe plus en BD
     */
    @Test
    @DisplayName("Supprimer une ligne de commande via l’API")
    void deleteOrderLine_shouldRemoveLineFromDatabase() throws Exception {
        // 1) Préparer commande + ligne
        Order order = orderRepository.save(buildOrder());
        OrderLine line = orderLineRepository.save(
                OrderLine.builder()
                        .order(order)
                        .productId(9L)
                        .quantity(1)
                        .unitPrice(50.0)
                        .build()
        );

        Long orderId = order.getId();
        Long lineId = line.getId();

        // 2) DELETE /api/orders/{orderId}/lines/{lineId}
        mockMvc.perform(delete("/api/orders/{orderId}/lines/{lineId}", orderId, lineId))
                .andExpect(status().isNoContent());

        // 3) Vérifier que la ligne a été supprimée
        Optional<OrderLine> deleted = orderLineRepository.findById(lineId);
        assertThat(deleted).isEmpty();
    }
}
