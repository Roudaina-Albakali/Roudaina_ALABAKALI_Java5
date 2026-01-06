package org.example.orderservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.controller.OrderController;
import org.example.orderservice.service.imp.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests unitaires du OrderController.
 *
 * Ici on teste seulement la couche Controller :
 *  - on mocke OrderService
 *  - on vérifie les codes HTTP et le JSON retourné.
 */
@ExtendWith(SpringExtension.class)
@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService; // le service est mocké

    @Autowired
    private ObjectMapper objectMapper;

    // Méthode utilitaire pour construire un OrderDTO simple
    private OrderDTO buildOrderDTO() {
        return OrderDTO.builder()
                .id(null)              // pas encore persisté
                .clientId(10L)
                .orderDate(null)       // on évite les problèmes de sérialisation de date
                .status("NEW")
                .totalAmount(100.0)
                .orderLines(null)      // pas nécessaire pour les tests simples
                .build();
    }

    @Test
    @DisplayName("POST /api/orders doit créer une commande et renvoyer 201")
    void createOrder_shouldReturnCreated() throws Exception {
        // GIVEN
        OrderDTO requestDTO = buildOrderDTO();
        OrderDTO responseDTO = buildOrderDTO();
        responseDTO.setId(1L); // la BD a généré un id

        when(orderService.createOrder(any(OrderDTO.class))).thenReturn(responseDTO);

        // WHEN + THEN
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.clientId").value(10L))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    @DisplayName("GET /api/orders doit renvoyer la liste des commandes (200)")
    void getAllOrders_shouldReturnList() throws Exception {
        // GIVEN
        OrderDTO order1 = buildOrderDTO();
        order1.setId(1L);
        OrderDTO order2 = buildOrderDTO();
        order2.setId(2L);

        List<OrderDTO> list = Arrays.asList(order1, order2);
        when(orderService.getAllOrders()).thenReturn(list);

        // WHEN + THEN
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    @DisplayName("GET /api/orders/{id} doit renvoyer la commande (200)")
    void getOrderById_shouldReturnOrder() throws Exception {
        // GIVEN
        OrderDTO orderDTO = buildOrderDTO();
        orderDTO.setId(1L);

        when(orderService.getOrderById(1L)).thenReturn(orderDTO);

        // WHEN + THEN
        mockMvc.perform(get("/api/orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.clientId").value(10L));
    }

    @Test
    @DisplayName("PUT /api/orders/{id} doit mettre à jour la commande (200)")
    void updateOrder_shouldReturnUpdatedOrder() throws Exception {
        // GIVEN
        OrderDTO requestDTO = buildOrderDTO();
        OrderDTO updatedDTO = buildOrderDTO();
        updatedDTO.setId(1L);
        updatedDTO.setStatus("VALIDATED");

        when(orderService.updateOrder(eq(1L), any(OrderDTO.class))).thenReturn(updatedDTO);

        // WHEN + THEN
        mockMvc.perform(put("/api/orders/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("VALIDATED"));
    }

    @Test
    @DisplayName("DELETE /api/orders/{id} doit supprimer la commande (204)")
    void deleteOrder_shouldReturnNoContent() throws Exception {
        // GIVEN
        doNothing().when(orderService).deleteOrder(1L);

        // WHEN + THEN
        mockMvc.perform(delete("/api/orders/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
