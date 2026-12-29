package com.example.Agent_safety_gateway.audit;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AuditRepository {

    private final JdbcTemplate jdbc;

    public AuditRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Joins the current transaction: an action cannot be saved without its log entry
    public void record(String actor, String tool, String input, String decision,
            Long approvalId, String result) {
        jdbc.update("""
                INSERT INTO audit_log (actor, tool, input, decision, approval_id, result)
                VALUES (?, ?, ?, ?, ?, ?)
                """, actor, tool, input, decision, approvalId, result);
    }

    // Uses its own transaction, so the entry stays when the action is rolled back
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(String actor, String tool, String input, Long approvalId) {
        record(actor, tool, input, "FAILED", approvalId, "Failed, nothing was changed");
    }

    public List<AuditEntry> recent() {
        return jdbc.query("""
                SELECT to_char(created_at AT TIME ZONE 'Asia/Kolkata', 'DD Mon HH24:MI:SS') AS time,
                       actor, tool, input, decision, approval_id, result
                FROM audit_log ORDER BY id DESC LIMIT 100
                """, (rs, row) -> new AuditEntry(rs.getString("time"), rs.getString("actor"),
                        rs.getString("tool"), rs.getString("input"), rs.getString("decision"),
                        rs.getObject("approval_id", Long.class), rs.getString("result")));
    }
}
