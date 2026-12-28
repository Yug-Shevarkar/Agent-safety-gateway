package com.example.Agent_safety_gateway.gateway;

import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// For testing the rules: returns the decision and runs nothing
@RestController
public class GatewayController {

    private final GatewayService gateway;

    public GatewayController(GatewayService gateway) {
        this.gateway = gateway;
    }

    @PostMapping("/api/gateway/check")
    public Map<String, Decision> check(@RequestBody ToolRequest request) {
        return Map.of("decision", gateway.decide(request));
    }
}
