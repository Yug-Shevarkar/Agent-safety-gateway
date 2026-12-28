CREATE TABLE policy_limits (
    name        VARCHAR(50) PRIMARY KEY,
    limit_value NUMERIC(10, 2) NOT NULL CHECK (limit_value >= 0)
);

CREATE TABLE blocked_actions (
    tool VARCHAR(50) PRIMARY KEY
);

INSERT INTO policy_limits (name, limit_value) VALUES
    ('auto_refund_limit', 2000),
    ('daily_refund_limit', 2000);

INSERT INTO blocked_actions (tool) VALUES ('deleteCustomer');
