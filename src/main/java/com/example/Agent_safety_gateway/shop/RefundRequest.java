package com.example.Agent_safety_gateway.shop;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RefundRequest(
        @NotNull Long orderId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotBlank @Size(max = 255) String reason) {
}
