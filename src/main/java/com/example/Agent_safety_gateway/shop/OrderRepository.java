package com.example.Agent_safety_gateway.shop;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    // Locks the order row so two refunds cannot be checked at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> findForUpdate(@Param("id") Long id);

    // Locks the customer row until the transaction ends
    @Query(value = "SELECT id FROM customers WHERE id = :customerId FOR UPDATE", nativeQuery = true)
    Long lockCustomer(@Param("customerId") Long customerId);
}
