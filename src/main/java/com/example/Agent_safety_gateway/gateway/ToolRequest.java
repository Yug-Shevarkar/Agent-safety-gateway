package com.example.Agent_safety_gateway.gateway;

import java.util.Map;

// customerId comes from the application, never from the AI model
public record ToolRequest(String tool, Map<String, Object> arguments, Long customerId) {

    public ToolRequest(String tool, Map<String, Object> arguments) {
        this(tool, arguments, null);
    }
}
