-- Demo data so the UI has something to show on first start.
INSERT INTO category (id, name, parent_id) VALUES (1, 'Electronics', NULL);
INSERT INTO category (id, name, parent_id) VALUES (2, 'Computers', 1);
INSERT INTO category (id, name, parent_id) VALUES (3, 'Laptops', 2);
INSERT INTO category (id, name, parent_id) VALUES (4, 'Accessories', 2);
INSERT INTO category (id, name, parent_id) VALUES (5, 'Phones', 1);
INSERT INTO category (id, name, parent_id) VALUES (6, 'Home & Kitchen', NULL);
INSERT INTO category (id, name, parent_id) VALUES (7, 'Coffee Makers', 6);
INSERT INTO category (id, name, parent_id) VALUES (8, 'Books', NULL);

ALTER TABLE category ALTER COLUMN id RESTART WITH 100;

INSERT INTO product (name, description, category_id, price_amount, price_currency, price_eur, exchange_rate, rate_date)
VALUES ('ThinkPad X1 Carbon', '14" business ultrabook, 32 GB RAM, 1 TB SSD', 3, 1899.0000, 'EUR', 1899.00, 1.00000000, DATE '2026-12-01'),
       ('MacBook Air 13', 'M4 chip, 16 GB RAM, 512 GB SSD', 3, 1299.0000, 'USD', 1202.67, 1.08010000, DATE '2026-12-01'),
       ('USB-C Docking Station', 'Dual 4K display support, 100 W power delivery', 4, 149.9900, 'GBP', 179.06, 0.83765000, DATE '2026-12-01'),
       ('Pixel 10', '128 GB, Obsidian', 5, 899.0000, 'EUR', 899.00, 1.00000000, DATE '2026-12-01'),
       ('Espresso Machine', 'Dual boiler with PID temperature control', 7, 1650.0000, 'CHF', 1771.77, 0.93127000, DATE '2026-12-01'),
       ('Refactoring (2nd Edition)', 'Martin Fowler', 8, 49.9900, 'EUR', 49.99, 1.00000000, DATE '2026-12-01');
