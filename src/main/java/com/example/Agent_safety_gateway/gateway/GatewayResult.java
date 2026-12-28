package com.example.Agent_safety_gateway.gateway;

public record GatewayResult<T>(Decision decision, T output) {
}
