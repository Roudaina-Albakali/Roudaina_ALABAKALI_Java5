package org.example.orderservice;

import java.util.Optional;

import org.example.orderservice.DAO.imp.OrderDAO;
import org.example.orderservice.DAO.imp.OrderLineDAO;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.service.imp.OrderLineService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Tests unitaires pour OrderLineService.
 *
 * Ici on teste uniquement la logique métier de la couche Service :
 *  - on MOCK les DAO (pas de vraie base de données)
 *  - on vérifie le comportement et les exceptions.
 */
@ExtendWith(MockitoExtension.class)
public class OrderLineServiceTest {

    @Mock
    private OrderDAO orderDAO;

    @Mock
    private OrderLineDAO orderLineDAO;

    @InjectMocks
    private OrderLineService orderLineService;

    private Order order;
    private OrderLine orderLine;

    @BeforeEach
    void setUp() {
        // Commande de base pour les tests
        order = Order.builder()
                .id(1L)
                .clientId(10L)
                .build();

        // Ligne de commande de base
        orderLine = OrderLine.builder()
                .id(100L)
                .order(order)
                .productId(5L)
                .quantity(3)
                .unitPrice(9.99)
                .build();
    }

    /**
     * Test de la méthode addOrderLine :
     *  - la commande existe
     *  - la ligne est sauvegardée
     *  - un DTO correct est renvoyé
     */
    @Test
    void addOrderLine_shouldCreateOrderLine_whenOrderExists() {
        Long orderId = 1L;

        // DTO envoyé au service
        OrderLineDTO inputDto = OrderLineDTO.builder()
                .productId(5L)
                .quantity(3)
                .unitPrice(9.99)
                .build();

        // Le DAO retourne la commande trouvée
        when(orderDAO.findById(orderId)).thenReturn(order);

        // Le DAO sauvegarde la ligne et lui donne un id
        when(orderLineDAO.save(any(OrderLine.class))).thenAnswer(invocation -> {
            OrderLine saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        // Appel du service
        OrderLineDTO result = orderLineService.addOrderLine(orderId, inputDto);

        // Vérifications
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(orderId, result.getOrderId());
        assertEquals(5L, result.getProductId());
        assertEquals(3, result.getQuantity());
        assertEquals(9.99, result.getUnitPrice());

        // On vérifie que save() a bien été appelé une fois
        verify(orderLineDAO, times(1)).save(any(OrderLine.class));
    }

    /**
     * Test de la méthode getOrderLine :
     *  - la commande existe
     *  - la ligne existe et appartient bien à cette commande
     */
    @Test
    void getOrderLine_shouldReturnDTO_whenOrderAndLineMatch() {
        Long orderId = 1L;
        Long lineId = 100L;

        when(orderDAO.findById(orderId)).thenReturn(order);
        when(orderLineDAO.findById(lineId)).thenReturn(Optional.of(orderLine));

        OrderLineDTO result = orderLineService.getOrderLine(orderId, lineId);

        assertNotNull(result);
        assertEquals(lineId, result.getId());
        assertEquals(orderId, result.getOrderId());
        assertEquals(orderLine.getProductId(), result.getProductId());
        assertEquals(orderLine.getQuantity(), result.getQuantity());
        assertEquals(orderLine.getUnitPrice(), result.getUnitPrice());
    }

    /**
     * Test de la méthode getOrderLine :
     *  - la ligne existe mais n'appartient PAS à la commande
     *  -> on doit lever une BAD_REQUEST.
     */
    @Test
    void getOrderLine_shouldThrowBadRequest_whenLineDoesNotBelongToOrder() {
        Long orderId = 1L;
        Long lineId = 100L;

        // commande 1
        when(orderDAO.findById(orderId)).thenReturn(order);

        // ligne attachée à une AUTRE commande
        Order otherOrder = Order.builder().id(2L).build();
        OrderLine otherLine = OrderLine.builder()
                .id(lineId)
                .order(otherOrder)
                .productId(5L)
                .quantity(3)
                .unitPrice(9.99)
                .build();

        when(orderLineDAO.findById(lineId)).thenReturn(Optional.of(otherLine));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderLineService.getOrderLine(orderId, lineId)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    /**
     * Test de la méthode deleteOrderLine :
     *  - tout est correct
     *  - on vérifie que delete() est bien appelé.
     */
    @Test
    void deleteOrderLine_shouldDelete_whenOrderAndLineMatch() {
        Long orderId = 1L;
        Long lineId = 100L;

        when(orderDAO.findById(orderId)).thenReturn(order);
        when(orderLineDAO.findById(lineId)).thenReturn(Optional.of(orderLine));

        orderLineService.deleteOrderLine(orderId, lineId);

        // Vérifier que la suppression a été faite
        verify(orderLineDAO, times(1)).delete(orderLine);
    }

    /**
     * Test de deleteOrderLine :
     *  - la ligne n'existe pas
     *  -> NOT_FOUND.
     */
    @Test
    void deleteOrderLine_shouldThrowNotFound_whenLineDoesNotExist() {
        Long orderId = 1L;
        Long lineId = 999L;

        when(orderDAO.findById(orderId)).thenReturn(order);
        when(orderLineDAO.findById(lineId)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderLineService.deleteOrderLine(orderId, lineId)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
