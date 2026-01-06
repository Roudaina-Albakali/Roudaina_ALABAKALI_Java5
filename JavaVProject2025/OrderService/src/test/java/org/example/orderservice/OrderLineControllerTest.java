package org.example.orderservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.controller.OrderLineController;
import org.example.orderservice.service.imp.OrderLineService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests unitaires du OrderLineController.
 *
 * On teste seulement la couche Controller :
 *  - service OrderLineService mocké
 *  - vérification des codes HTTP et du JSON.
 */
@ExtendWith(SpringExtension.class)
@WebMvcTest(OrderLineController.class)
public class OrderLineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderLineService orderLineService; // mock du service

    @Autowired
    private ObjectMapper objectMapper;

    // Méthode utilitaire pour construire un OrderLineDTO
    private OrderLineDTO buildOrderLineDTO() {
        return OrderLineDTO.builder()
                .id(null)         // pas encore persisté
                .orderId(null)    // sera pris depuis le path {orderId}
                .productId(5L)
                .quantity(3)
                .unitPrice(10.0)
                .build();
    }

    @Test
    @DisplayName("POST /api/orders/{orderId}/lines doit créer une ligne de commande (201)")
    void addOrderLine_shouldReturnCreated() throws Exception {
        Long orderId = 1L;

        OrderLineDTO requestDTO = buildOrderLineDTO();

        OrderLineDTO responseDTO = buildOrderLineDTO();
        responseDTO.setId(100L);
        responseDTO.setOrderId(orderId);

        when(orderLineService.addOrderLine(eq(orderId), any(OrderLineDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/orders/{orderId}/lines", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.productId").value(5L))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.unitPrice").value(10.0));
    }

    @Test
    @DisplayName("GET /api/orders/{orderId}/lines/{lineId} doit renvoyer la ligne (200)")
    void getOrderLine_shouldReturnLine() throws Exception {
        Long orderId = 1L;
        Long lineId = 100L;

        OrderLineDTO lineDTO = buildOrderLineDTO();
        lineDTO.setId(lineId);
        lineDTO.setOrderId(orderId);

        when(orderLineService.getOrderLine(orderId, lineId)).thenReturn(lineDTO);

        mockMvc.perform(get("/api/orders/{orderId}/lines/{lineId}", orderId, lineId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(lineId))
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.productId").value(5L));
    }

    @Test
    @DisplayName("DELETE /api/orders/{orderId}/lines/{lineId} doit supprimer la ligne (204)")
    void deleteOrderLine_shouldReturnNoContent() throws Exception {
        Long orderId = 1L;
        Long lineId = 100L;

        doNothing().when(orderLineService).deleteOrderLine(orderId, lineId);

        mockMvc.perform(delete("/api/orders/{orderId}/lines/{lineId}", orderId, lineId))
                .andExpect(status().isNoContent());
    }
}
