package com.example.Agent_safety_gateway.approval;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ApprovalRepository {

    private final JdbcTemplate jdbc;

    public ApprovalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Long create(Long orderId, BigDecimal amount, String reason) {
        return jdbc.queryForObject(
                "INSERT INTO approvals (order_id, amount, reason) VALUES (?, ?, ?) RETURNING id",
                Long.class, orderId, amount, reason);
    }

    public List<Approval> findPending() {
        return jdbc.query("""
                SELECT id, order_id, amount, reason FROM approvals
                WHERE status = 'PENDING' AND expires_at > now() ORDER BY id
                """, (rs, row) -> new Approval(rs.getLong("id"), rs.getLong("order_id"),
                        rs.getBigDecimal("amount"), rs.getString("reason")));
    }

    public Approval findById(Long id) {
        return jdbc.queryForObject("SELECT id, order_id, amount, reason FROM approvals WHERE id = ?",
                (rs, row) -> new Approval(rs.getLong("id"), rs.getLong("order_id"),
                        rs.getBigDecimal("amount"), rs.getString("reason")), id);
    }

    // Changes PENDING to the new status in one step, so only one caller can succeed
    public boolean decide(Long id, String status, String manager) {
        return jdbc.update("""
                UPDATE approvals SET status = ?, decided_by = ?, decided_at = now()
                WHERE id = ? AND status = 'PENDING' AND expires_at > now()
                """, status, manager, id) == 1;
    }
}
