package com.example.Agent_safety_gateway.gateway;

import java.math.BigDecimal;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;

@Service
public class GatewayService {

    // Day 4 moves this limit to the database
    private static final BigDecimal REFUND_LIMIT = new BigDecimal("2000");

    public Decision decide(ToolRequest request) {
        try {
            return switch (request.tool()) {
                case "getOrder" -> Decision.ALLOW;
                case "refundOrder" -> decideRefund(request);
                case "deleteCustomer" -> Decision.BLOCK;
                default -> Decision.BLOCK;
            };
        } catch (RuntimeException e) {
            // Fail closed: if the gateway cannot decide, nothing runs
            return Decision.BLOCK;
        }
    }

    // The action runs only when the decision is ALLOW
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
        return amount.compareTo(REFUND_LIMIT) > 0 ? Decision.APPROVAL : Decision.ALLOW;
    }
}
