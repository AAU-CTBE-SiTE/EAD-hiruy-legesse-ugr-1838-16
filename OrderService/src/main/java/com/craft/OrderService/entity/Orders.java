package com.craft.OrderService.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "orders")
@Data
public class Orders {

    @Id
    private String id;
    private String customerId;
    private String product;
    private Double amount;
}
