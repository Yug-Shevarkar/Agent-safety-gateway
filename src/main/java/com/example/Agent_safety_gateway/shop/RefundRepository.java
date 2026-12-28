package com.example.Agent_safety_gateway.shop;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    @Query("select coalesce(sum(r.amount), 0) from Refund r where r.orderId = :orderId")
    BigDecimal totalForOrder(@Param("orderId") Long orderId);

    @Query("""
            select coalesce(sum(r.amount), 0) from Refund r, CustomerOrder o
            where r.orderId = o.id and o.customerId = :customerId and r.createdAt >= :since
            """)
    BigDecimal totalForCustomerSince(@Param("customerId") Long customerId, @Param("since") Instant since);
}
