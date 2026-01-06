package org.example.orderservice.service.imp;

import java.time.LocalDateTime; 
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.example.orderservice.DAO.imp.OrderDAO;
import org.example.orderservice.DAO.imp.OrderLineDAO;
import org.example.orderservice.DTO.OrderDTO;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.service.IOrderService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service pour la gestion des commandes.
 */
@Service
public class OrderService implements IOrderService {

    private final OrderDAO orderDAO;
    private final OrderLineDAO orderLineDAO;

    public OrderService(OrderDAO orderDAO, OrderLineDAO orderLineDAO) {
        this.orderDAO = orderDAO;
        this.orderLineDAO = orderLineDAO;
    }

    // CREATE : créer une commande
   @Override
    public OrderDTO createOrder(OrderDTO orderDTO) {
    // Vérifier que le status est bien fourni (valeur dynamique imposée par le client)
        if (orderDTO.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }

        Order order = mapToEntity(orderDTO);

    // Si la date n'est pas envoyée, on met la date actuelle
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDateTime.now());
        }
        Order savedOrder = orderDAO.save(order);

        List<OrderLine> lines = new ArrayList<>();

    if (orderDTO.getOrderLines() != null) {
        for (OrderLineDTO dto : orderDTO.getOrderLines()) {

            OrderLine line = OrderLine.builder()
                    .productId(dto.getProductId())
                    .quantity(dto.getQuantity())
                    .unitPrice(0.0)      
                    .order(savedOrder)   // lien FK vers la commande
                    .build();

            lines.add(line);
        }

        for (OrderLine line : lines) {
            orderLineDAO.save(line);
        }     

    }

    //  Appeler ProductService pour diminuer le stock
    RestTemplate restTemplate = new RestTemplate();

    if (orderDTO.getOrderLines() != null) {
        for (OrderLineDTO dto : orderDTO.getOrderLines()) {

            String url = "http://localhost:8082/api/products/"
                    + dto.getProductId()
                    + "/decrease-stock?quantity="
                    + dto.getQuantity();

            restTemplate.put(url, null);   // appel REST
        }
    }

    OrderDTO result = mapToDTO(savedOrder);
    if (orderDTO.getOrderLines() != null) {
         result.setOrderLines(mapOrderLinesToDTO(lines));
        }

    return result;
    }


    //  récupérer toutes les commandes avec leurs lignes
    @Override
    public List<OrderDTO> getAllOrders() {
        List<OrderDTO> orders = new ArrayList<>();

        for (Order order : orderDAO.findAll()) {
            List<OrderLineDTO> orderLineDTOs =
                    mapOrderLinesToDTO(orderLineDAO.findByOrder(order));

            OrderDTO orderDTO = mapToDTO(order);
            orderDTO.setOrderLines(orderLineDTOs);
            orders.add(orderDTO);
        }

        return orders;
    }

    // récupérer une commande par son id avec ses lignes
    @Override
    public OrderDTO getOrderById(Long id) {
        Order order = orderDAO.findById(id);
        OrderDTO orderDTO = mapToDTO(order);

        List<OrderLineDTO> orderLineDTOs =
                mapOrderLinesToDTO(orderLineDAO.findByOrder(order));

        orderDTO.setOrderLines(orderLineDTOs);

        return orderDTO;
    }

    // mettre à jour une commande
    @Override
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        // Récupérer la commande existante
        Order existingOrder = orderDAO.findById(id);

        // Mettre à jour les champs si présents dans le DTO
        if (orderDTO.getClientId() != null) {
            existingOrder.setClientId(orderDTO.getClientId());
        }
        if (orderDTO.getOrderDate() != null) {
            existingOrder.setOrderDate(orderDTO.getOrderDate());
        }
        if (orderDTO.getStatus() != null) {
            existingOrder.setStatus(orderDTO.getStatus());
        }
        if (orderDTO.getTotalAmount() != 0) {
            existingOrder.setTotalAmount(orderDTO.getTotalAmount());
        }

        // Sauvegarder la commande mise à jour
        Order updatedOrder = orderDAO.save(existingOrder);

        // Retourner la commande mise à jour en DTO
        return mapToDTO(updatedOrder);
    }

    //  supprimer une commande
    @Override
    public void deleteOrder(Long id) {
        // Récupérer la commande
        Order order = orderDAO.findById(id);
        // Supprimer en base
        orderDAO.delete(order);
    }

    // Map Order -> OrderDTO (sans les lignes)
    private OrderDTO mapToDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .clientId(order.getClientId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .build();
    }

    private Order mapToEntity(OrderDTO orderDTO) {
        return Order.builder()
                .id(orderDTO.getId())
                .clientId(orderDTO.getClientId())
                .orderDate(orderDTO.getOrderDate())
                .status(orderDTO.getStatus())
                .totalAmount(orderDTO.getTotalAmount())
                .build();
    }

    private List<OrderLineDTO> mapOrderLinesToDTO(List<OrderLine> orderLines) {
        return orderLines.stream()
                .map(line -> OrderLineDTO.builder()
                        .id(line.getId())
                        .productId(line.getProductId())
                        .quantity(line.getQuantity())
                        .unitPrice(line.getUnitPrice())
                        .orderId(line.getOrder().getId())
                        .build())
                .collect(Collectors.toList());
    }
}
