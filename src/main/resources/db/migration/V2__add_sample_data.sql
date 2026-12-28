INSERT INTO customers (id, name, email) VALUES
    (1, 'Asha Test', 'asha@example.com'),
    (2, 'Ravi Test', 'ravi@example.com');

INSERT INTO orders (id, customer_id, item, amount, status) VALUES
    (101, 1, 'Wireless mouse', 799.00, 'DELIVERED'),
    (102, 1, 'Office chair', 8000.00, 'DELIVERED'),
    (103, 2, 'Keyboard', 1500.00, 'SHIPPED');
