package com.example.Agent_safety_gateway.shop;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    @Query("select coalesce(sum(r.amount), 0) from Refund r where r.orderId = :orderId")
    BigDecimal totalForOrder(@Param("orderId") Long orderId);
}
