package com.example.Agent_safety_gateway.approval;

import java.math.BigDecimal;

public record Approval(Long id, Long orderId, BigDecimal amount, String reason) {
}
