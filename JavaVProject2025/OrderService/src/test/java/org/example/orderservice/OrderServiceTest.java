package org.example.orderservice;

import java.time.LocalDateTime;
import java.util.List;

import org.example.orderservice.DAO.imp.OrderDAO;
import org.example.orderservice.DAO.imp.OrderLineDAO;
import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.service.imp.OrderService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

/**
 * Tests unitaires pour OrderService (sans OrderLineSummaryDTO).
 */
@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderDAO orderDAO;

    @Mock
    private OrderLineDAO orderLineDAO;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private OrderLine orderLine;

    @BeforeEach
    void setUp() {
        order = Order.builder()
                .id(1L)
                .clientId(10L)
                .orderDate(LocalDateTime.now())
                .status("NEW")
                .totalAmount(99.90)
                .build();

        orderLine = OrderLine.builder()
                .id(100L)
                .order(order)
                .productId(5L)
                .quantity(3)
                .unitPrice(9.99)
                .build();
    }

    /**
     * Test createOrder().
     */
    @Test
    void createOrder_shouldSaveAndReturnDTO() {
        OrderDTO input = OrderDTO.builder()
                .clientId(10L)
                .orderDate(order.getOrderDate())
                .status("NEW")
                .totalAmount(99.90)
                .build();

        when(orderDAO.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        OrderDTO result = orderService.createOrder(input);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(input.getClientId(), result.getClientId());
    }

    /**
     * Test getAllOrders().
     */
    @Test
    void getAllOrders_shouldReturnDTOListWithLines() {
        when(orderDAO.findAll()).thenReturn(List.of(order));
        when(orderLineDAO.findByOrder(order)).thenReturn(List.of(orderLine));

        List<OrderDTO> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        OrderDTO dto = result.get(0);

        assertEquals(order.getId(), dto.getId());
        assertNotNull(dto.getOrderLines());
        assertEquals(1, dto.getOrderLines().size());

        OrderLineDTO lineDTO = dto.getOrderLines().get(0);
        assertEquals(orderLine.getId(), lineDTO.getId());
        assertEquals(orderLine.getProductId(), lineDTO.getProductId());
    }

    /**
     * Test getOrderById().
     */
    @Test
    void getOrderById_shouldReturnDTOWithLines() {
        Long id = 1L;

        when(orderDAO.findById(id)).thenReturn(order);
        when(orderLineDAO.findByOrder(order)).thenReturn(List.of(orderLine));

        OrderDTO dto = orderService.getOrderById(id);

        assertNotNull(dto);
        assertEquals(1, dto.getOrderLines().size());
        assertEquals(orderLine.getId(), dto.getOrderLines().get(0).getId());
    }

    /**
     * Test updateOrder().
     */
    @Test
    void updateOrder_shouldUpdateFieldsWhenPresent() {
        Long id = 1L;

        Order existing = Order.builder()
                .id(id)
                .clientId(10L)
                .orderDate(LocalDateTime.now().minusDays(1))
                .status("NEW")
                .totalAmount(50.0)
                .build();

        when(orderDAO.findById(id)).thenReturn(existing);

        OrderDTO update = OrderDTO.builder()
                .clientId(20L)
                .orderDate(LocalDateTime.now())
                .status("VALIDATED")
                .totalAmount(150.0)
                .build();

        when(orderDAO.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.updateOrder(id, update);

        assertEquals(20L, result.getClientId());
        assertEquals("VALIDATED", result.getStatus());
        assertEquals(150.0, result.getTotalAmount());
    }

    /**
     * Test deleteOrder().
     */
    @Test
    void deleteOrder_shouldCallDelete() {
        Long id = 1L;

        when(orderDAO.findById(id)).thenReturn(order);

        orderService.deleteOrder(id);

        verify(orderDAO, times(1)).delete(order);
    }
}
