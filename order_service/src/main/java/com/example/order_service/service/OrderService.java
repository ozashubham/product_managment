package com.example.order_service.service;

import com.example.order_service.dto.InventoryResponse;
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
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderService {

    @Autowired
    private final OrderRepository orderRepository;
    @Autowired
    private final WebClient webClient;

    public void placeOrder(OrderRequest orderRequest) {
        Order order = Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .orderLineItemsList(orderRequest.getOrderLineItemsList().stream().map(this::mapToOrderLineRequestToOrderLine).toList()).build();

        List<String> skuCodeList= order.getOrderLineItemsList().stream().
                map(OrderLineItems::getSkuCode).toList();
        InventoryResponse[] inventoryResponses =webClient.get().
                uri("http://localhost:8082/api/inventory",
                        uriBuilder ->uriBuilder.queryParam("skuCode",skuCodeList).build() )
                        .retrieve()
                                .bodyToMono(InventoryResponse[].class)
                                        .block();
        assert inventoryResponses != null;
        boolean availableProduct=Arrays.stream(inventoryResponses).allMatch(InventoryResponse::isInStock);

      if (availableProduct) {
          orderRepository.save(order);
      }else {
          throw new  IllegalArgumentException("product not available");
      }
    }

    private OrderLineItems mapToOrderLineRequestToOrderLine(OrderLineItemsRequest orderLineItemsRequest) {

        return OrderLineItems.builder().price(orderLineItemsRequest.getPrice())
                .quantity(orderLineItemsRequest.getQuantity())
                .skuCode(orderLineItemsRequest.getSkuCode())
                .build();
    }

}
