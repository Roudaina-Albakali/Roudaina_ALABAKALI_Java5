package org.example.orderservice;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Test d’intégration pour OrderController.
 *
 * Ici on teste le “vrai” chemin :
 *  HTTP → Controller → Service → DAO/Repository → Base de données (H2)
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = Replace.ANY) // H2 en mémoire pour les tests
@Transactional                                     // rollback automatique après chaque test
public class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Scénario complet :
     *  - POST /api/orders  : créer une commande
     *  - GET  /api/orders/{id} : récupérer la commande créée
     */
    @Test
    @DisplayName("Créer puis récupérer une commande (flux complet HTTP → DB)")
    void createThenGetOrder_shouldWork() throws Exception {
        // --------- 1) Construire le DTO de requête ----------
        OrderDTO orderDTO = OrderDTO.builder()
                .clientId(1L)
                .orderDate(LocalDateTime.now())
                .status("NEW")
                .totalAmount(150.0)
                .build();

        String body = objectMapper.writeValueAsString(orderDTO);

        // --------- 2) Appeler POST /api/orders ----------
        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clientId").value(1L))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();

        // Récupérer l'id retourné par l'API
        String jsonResponse = result.getResponse().getContentAsString();
        OrderDTO createdOrder = objectMapper.readValue(jsonResponse, OrderDTO.class);
        Long createdId = createdOrder.getId();

        // Vérifier que la commande est bien en base
        Optional<Order> optionalOrder = orderRepository.findById(createdId);
        assertThat(optionalOrder).isPresent();
        assertThat(optionalOrder.get().getClientId()).isEqualTo(1L);

        // --------- 3) Appeler GET /api/orders/{id} ----------
        mockMvc.perform(get("/api/orders/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.clientId").value(1L))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    /**
     * Scénario simple :
     *  - créer une commande directement en base
     *  - DELETE /api/orders/{id}
     *  - vérifier qu’elle n’existe plus
     */
    @Test
    @DisplayName("Supprimer une commande via l’API")
    void deleteOrder_shouldRemoveFromDatabase() throws Exception {
        // Préparer une commande en base
        Order order = Order.builder()
                .clientId(2L)
                .orderDate(LocalDateTime.now())
                .status("NEW")
                .totalAmount(200.0)
                .build();
        Order saved = orderRepository.save(order);

        // Appeler DELETE /api/orders/{id}
        mockMvc.perform(delete("/api/orders/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        // Vérifier qu’elle a été supprimée
        Optional<Order> deleted = orderRepository.findById(saved.getId());
        assertThat(deleted).isEmpty();
    }
}
