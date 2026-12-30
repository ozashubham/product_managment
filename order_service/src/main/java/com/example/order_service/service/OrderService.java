package com.example.order_service.service;

import com.example.order_service.dto.OrderLineItemsRequest;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.model.Order;
import com.example.order_service.model.OrderLineItems;
import com.example.order_service.repository.OrderRepository;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderService {

    @Autowired
    private final OrderRepository orderRepository;

    public void placeOrder(OrderRequest orderRequest) {
        Order order = Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .orderLineItemsList(orderRequest.getOrderLineItemsList().stream().map(this::mapToOrderLineRequestToOrderLine).toList()).build();
    orderRepository.save(order);
    }

    private OrderLineItems mapToOrderLineRequestToOrderLine(OrderLineItemsRequest orderLineItemsRequest) {

        return OrderLineItems.builder().price(orderLineItemsRequest.getPrice())
                .quantity(orderLineItemsRequest.getQuantity())
                .skuCode(orderLineItemsRequest.getSkuCode())
                .build();
    }

}
