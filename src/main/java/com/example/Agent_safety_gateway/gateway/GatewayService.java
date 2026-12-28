package com.example.Agent_safety_gateway.gateway;

import com.example.Agent_safety_gateway.shop.CustomerOrder;
import com.example.Agent_safety_gateway.shop.OrderRepository;
import com.example.Agent_safety_gateway.shop.RefundRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GatewayService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final PolicyRepository policies;
    private final OrderRepository orders;
    private final RefundRepository refunds;

    public GatewayService(PolicyRepository policies, OrderRepository orders, RefundRepository refunds) {
        this.policies = policies;
        this.orders = orders;
        this.refunds = refunds;
    }

    @Transactional
    public Decision decide(ToolRequest request) {
        try {
            if (policies.isBlocked(request.tool())) {
                return Decision.BLOCK;
            }
            return switch (request.tool()) {
                case "getOrder" -> Decision.ALLOW;
                case "refundOrder" -> decideRefund(request);
                default -> Decision.BLOCK;
            };
        } catch (RuntimeException e) {
            // Fail closed: if the gateway cannot decide, nothing runs
            return Decision.BLOCK;
        }
    }

    // One transaction: the lock is held while we check AND while the action runs
    @Transactional
    public <T> GatewayResult<T> execute(ToolRequest request, Supplier<T> action) {
        Decision decision = decide(request);
        T output = decision == Decision.ALLOW ? action.get() : null;
        return new GatewayResult<>(decision, output);
    }

    private Decision decideRefund(ToolRequest request) {
        BigDecimal amount = new BigDecimal(String.valueOf(request.arguments().get("amount")));
        if (amount.signum() <= 0) {
            return Decision.BLOCK;
        }

        // Find the customer from the order; never trust a customer id from the agent
        Long orderId = Long.valueOf(String.valueOf(request.arguments().get("orderId")));
        CustomerOrder order = orders.findById(orderId).orElseThrow();
        orders.lockCustomer(order.getCustomerId());

        if (amount.compareTo(policies.limit("auto_refund_limit")) > 0) {
            return Decision.APPROVAL;
        }

        Instant startOfToday = LocalDate.now(ZONE).atStartOfDay(ZONE).toInstant();
        BigDecimal total = refunds.totalForCustomerSince(order.getCustomerId(), startOfToday).add(amount);
        return total.compareTo(policies.limit("daily_refund_limit")) > 0 ? Decision.APPROVAL : Decision.ALLOW;
    }
}
