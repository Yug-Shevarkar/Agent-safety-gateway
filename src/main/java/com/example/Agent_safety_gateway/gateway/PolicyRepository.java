package com.example.Agent_safety_gateway.gateway;

import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Reads the rules on every call, so a change applies immediately
@Repository
public class PolicyRepository {

    private final JdbcTemplate jdbc;

    public PolicyRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public BigDecimal limit(String name) {
        return jdbc.queryForObject(
                "SELECT limit_value FROM policy_limits WHERE name = ?", BigDecimal.class, name);
    }

    public boolean isBlocked(String tool) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM blocked_actions WHERE tool = ?", Integer.class, tool);
        return count != null && count > 0;
    }
}
