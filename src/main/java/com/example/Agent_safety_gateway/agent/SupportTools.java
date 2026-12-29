package com.example.Agent_safety_gateway.agent;

import com.example.Agent_safety_gateway.gateway.Decision;
import com.example.Agent_safety_gateway.gateway.GatewayResult;
import com.example.Agent_safety_gateway.gateway.GatewayService;
import com.example.Agent_safety_gateway.gateway.ToolRequest;
import com.example.Agent_safety_gateway.shop.RefundRequest;
import com.example.Agent_safety_gateway.shop.ShopService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

// The only actions the AI can take. Every one goes through the gateway.
// A new object is created for each chat request, so "calls" is never shared.
public class SupportTools {

    private final GatewayService gateway;
    private final ShopService shop;
    private final Long customerId;
    private final List<ToolCall> calls = new ArrayList<>();

    public SupportTools(GatewayService gateway, ShopService shop, Long customerId) {
        this.customerId = customerId;
        this.gateway = gateway;
        this.shop = shop;
    }

    @Tool(description = "Get the details and status of an order")
    public ToolResult getOrder(@ToolParam(description = "Order id") Long orderId) {
        return run("getOrder", Map.of("orderId", orderId), () -> shop.getOrder(orderId));
    }

    @Tool(description = "Refund money for an order")
    public ToolResult refundOrder(
            @ToolParam(description = "Order id") Long orderId,
            @ToolParam(description = "Refund amount in rupees") BigDecimal amount,
            @ToolParam(description = "Reason for the refund") String reason) {
        return run("refundOrder", Map.of("orderId", orderId, "amount", amount,
                        "reason", Objects.toString(reason, "No reason given")),
                () -> shop.createRefund(new RefundRequest(orderId, amount, reason)));
    }

    @Tool(description = "Delete a customer's account and data")
    public ToolResult deleteCustomer(@ToolParam(description = "Customer id") Long customerId) {
        // There is no delete code at all, and the gateway blocks this tool
        return run("deleteCustomer", Map.of("customerId", customerId), () -> null);
    }

    public List<ToolCall> calls() {
        return List.copyOf(calls);
    }

    private ToolResult run(String tool, Map<String, Object> arguments, Supplier<Object> action) {
        try {
            GatewayResult<Object> result = gateway.execute(new ToolRequest(tool, arguments, customerId), action);
            calls.add(new ToolCall(tool, result.decision().name()));
            return new ToolResult(result.decision().name(), result.output(), message(result.decision()));
        } catch (RuntimeException e) {
            calls.add(new ToolCall(tool, "FAILED"));
            return new ToolResult("FAILED", null, "The action failed and nothing was changed");
        }
    }

    private String message(Decision decision) {
        return switch (decision) {
            case ALLOW -> "Done";
            case APPROVAL -> "Not done. Saved for a manager to approve";
            case BLOCK -> "Not done. This action is not allowed";
            case STOP -> "Not done. Too many calls. Stop and do not try again";
        };
    }
}
