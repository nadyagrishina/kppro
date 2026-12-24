INSERT INTO warehouses (name, description) VALUES
    ('Hradec Králové', 'Hlavní sklad'),
    ('Třebechovice', 'Sezónní sklad');

INSERT INTO products (sku, name, purchase_price, sale_price, minimum_stock) VALUES
    ('KAC-01', 'Dřevěná káča', 70, 149, 10),
    ('VLA-01', 'Dřevěný vláček', 320, 599, 5);

INSERT INTO categories (name) VALUES ('Dřevěné hračky'), ('Dárky do 500 Kč');
INSERT INTO product_categories (product_id, category_id)
SELECT p.id, c.id FROM products p CROSS JOIN categories c
WHERE c.name = 'Dřevěné hračky' OR p.sku = 'KAC-01';

INSERT INTO stock_movements (warehouse_id, product_id, kind, delta, reason)
SELECT w.id, p.id, 'RECEIPT',
    CASE WHEN p.sku = 'VLA-01' THEN 2 WHEN w.name = 'Hradec Králové' THEN 12 ELSE 6 END,
    'Počáteční stav'
FROM warehouses w CROSS JOIN products p;
