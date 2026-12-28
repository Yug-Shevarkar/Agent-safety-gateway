package com.example.Agent_safety_gateway.shop;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ShopService {

    private final OrderRepository orders;
    private final RefundRepository refunds;

    public ShopService(OrderRepository orders, RefundRepository refunds) {
        this.orders = orders;
        this.refunds = refunds;
    }

    public CustomerOrder getOrder(Long id) {
        return orders.findById(id).orElseThrow(() -> notFound(id));
    }

    @Transactional
    public Refund createRefund(RefundRequest request) {
        CustomerOrder order = orders.findForUpdate(request.orderId())
                .orElseThrow(() -> notFound(request.orderId()));

        BigDecimal total = refunds.totalForOrder(order.getId()).add(request.amount());
        if (total.compareTo(order.getAmount()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Refunds cannot be more than the order amount");
        }
        return refunds.save(new Refund(order.getId(), request.amount(), request.reason()));
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id);
    }
}
