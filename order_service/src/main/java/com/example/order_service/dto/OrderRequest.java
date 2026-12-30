package com.example.order_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class OrderRequest {

    private String orderNumber;
    private List<OrderLineItemsRequest> orderLineItemsList;

}
