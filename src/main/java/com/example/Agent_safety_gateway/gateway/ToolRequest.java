package com.example.Agent_safety_gateway.gateway;

import java.util.Map;

public record ToolRequest(String tool, Map<String, Object> arguments) {
}
