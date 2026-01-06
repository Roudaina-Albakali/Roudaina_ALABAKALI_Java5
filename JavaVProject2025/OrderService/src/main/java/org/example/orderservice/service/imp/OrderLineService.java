package org.example.orderservice.service.imp;

import org.example.orderservice.DAO.imp.OrderDAO;
import org.example.orderservice.DAO.imp.OrderLineDAO;
import org.example.orderservice.DTO.OrderLineDTO;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderLine;
import org.example.orderservice.service.IOrderLineService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderLineService implements IOrderLineService {

    private final OrderLineDAO orderLineDAO;
    private final OrderDAO orderDAO;

    // URL du microservice ProductService (il tourne sur le port 8082)
    private final String PRODUCT_APP_URL = "http://localhost:8082/api/products/";

    private final RestTemplate restTemplate;

    public OrderLineService(OrderLineDAO orderLineDAO, OrderDAO orderDAO) {
        this.orderLineDAO = orderLineDAO;
        this.orderDAO = orderDAO;
        this.restTemplate = new RestTemplate();
    }

    /**
     * CREATE : Ajouter une ligne de commande à une commande.
     */
    @Override
    public OrderLineDTO addOrderLine(Long orderId, OrderLineDTO orderLineDTO) {

        // Vérifier si la commande existe
        Order order = orderDAO.findById(orderId);

        // 1) Appeler ProductService pour diminuer le stock
        Long productId = orderLineDTO.getProductId();
        Integer quantity = orderLineDTO.getQuantity();

        String url = PRODUCT_APP_URL + productId + "/decrease-stock?quantity=" + quantity;

        try {
            // Appel HTTP PUT vers ProductService
            restTemplate.put(url, null);
        } catch (RestClientException e) {
            // Si ProductService renvoie une erreur (ex : stock insuffisant)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Error while decreasing stock for product " + productId,
                    e
            );
        }

        // 2) Si tout est OK côté stock, on crée la ligne de commande
        OrderLine orderLine = OrderLine.builder()
                .order(order)
                .productId(orderLineDTO.getProductId())
                .quantity(orderLineDTO.getQuantity())
                .unitPrice(orderLineDTO.getUnitPrice())
                .build();

        // Sauvegarder en BD
        OrderLine savedOrderLine = orderLineDAO.save(orderLine);

        return mapToDTO(savedOrderLine);
    }

    /**
     * READ : Récupérer une ligne de commande spécifique.
     */
    @Override
    public OrderLineDTO getOrderLine(Long orderId, Long orderLineId) {

        Order order = orderDAO.findById(orderId);

        OrderLine orderLine = orderLineDAO.findById(orderLineId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Order line not found"));

        if (!orderLine.getOrder().getId().equals(order.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order line does not belong to this order"
            );
        }

        return mapToDTO(orderLine);
    }

    /**
     * DELETE : Supprimer une ligne de commande.
     */
    @Override
    public void deleteOrderLine(Long orderId, Long orderLineId) {

        Order order = orderDAO.findById(orderId);

        OrderLine orderLine = orderLineDAO.findById(orderLineId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Order line not found"));

        if (!orderLine.getOrder().getId().equals(order.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order line does not belong to this order"
            );
        }

        orderLineDAO.delete(orderLine);
    }

    /**
     * Mapper OrderLine → OrderLineDTO.
     */
    private OrderLineDTO mapToDTO(OrderLine line) {
        return OrderLineDTO.builder()
                .id(line.getId())
                .orderId(line.getOrder().getId())
                .productId(line.getProductId())
                .quantity(line.getQuantity())
                .unitPrice(line.getUnitPrice())
                .build();
    }
}
