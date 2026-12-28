package com.example.Agent_safety_gateway.shop;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "refunds")
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    private Long orderId;

    private BigDecimal amount;
    private String reason;

    // Filled in by the database
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected Refund() {
    }

    public Refund(Long orderId, BigDecimal amount, String reason) {
        this.orderId = orderId;
        this.amount = amount;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getReason() { return reason; }
}
