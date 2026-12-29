package com.example.Agent_safety_gateway.audit;

public record AuditEntry(String time, String actor, String tool, String input,
        String decision, Long approvalId, String result) {
}
