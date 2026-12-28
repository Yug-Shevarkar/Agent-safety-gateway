package com.example.Agent_safety_gateway.shop;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id")
    private Long customerId;

    private String item;
    private BigDecimal amount;
    private String status;

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getItem() { return item; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
}
