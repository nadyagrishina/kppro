ALTER TABLE orders ADD COLUMN shipped_at timestamp with time zone;

CREATE TABLE order_revenue (
    order_id bigint NOT NULL,
    product_id bigint NOT NULL,
    category_id bigint NOT NULL REFERENCES categories(id),
    amount numeric(24,2) NOT NULL CHECK (amount >= 0),
    PRIMARY KEY (order_id, product_id, category_id),
    FOREIGN KEY (order_id, product_id) REFERENCES order_items(order_id, product_id)
);
CREATE INDEX orders_by_shipping ON orders(shipped_at);
CREATE INDEX movements_by_order ON stock_movements(order_id);
INSERT INTO customers(name,email) VALUES
    ('Ukázkový zákazník', 'demo@example.test');
