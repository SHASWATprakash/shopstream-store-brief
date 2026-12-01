INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-001', 'SKU-ELEC-001', 'Wireless Earbuds Pro', 'Clear, reliable sound for work and travel.',
       'Wireless earbuds with a compact charging case, made for commutes, calls, and everyday listening.',
       'ELECTRONICS', 79.99, 45, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-001');

INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-002', 'SKU-ELEC-002', 'USB-C Hub 7-Port', 'A practical expansion hub for a tidy desk.',
       'Seven useful ports in one compact hub for connecting a laptop to everyday desk accessories.',
       'ELECTRONICS', 34.99, 120, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-002');

INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-004', 'SKU-APP-002', 'Running Shorts — Navy', 'Lightweight shorts for active days.',
       'Comfortable navy running shorts designed for training, weekend runs, and everyday movement.',
       'APPAREL', 39.99, 55, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-004');

INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-005', 'SKU-HOME-001', 'Ceramic Pour-Over Set', 'A simple set for a slower coffee ritual.',
       'A ceramic pour-over coffee set for preparing a considered cup at home.',
       'HOME', 49.99, 22, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-005');

INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-007', 'SKU-ELEC-003', 'Portable Charger 20K', 'Reliable extra power while you travel.',
       'A high-capacity portable charger for keeping devices powered during travel and long days out.',
       'ELECTRONICS', 44.99, 18, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-007');

INSERT INTO products (id, sku, name, short_description, description, category, price, stock_level, status)
SELECT 'PRD-008', 'SKU-APP-003', 'Hoodie — Heather Grey', 'A soft everyday layer in heather grey.',
       'A comfortable heather grey hoodie for relaxed days, cool mornings, and easy layering.',
       'APPAREL', 54.99, 30, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 'PRD-008');

INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-001', 'audio'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-001' AND tag = 'audio');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-001', 'commute'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-001' AND tag = 'commute');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-001', 'wireless'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-001' AND tag = 'wireless');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-002', 'desk'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-002' AND tag = 'desk');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-002', 'laptop'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-002' AND tag = 'laptop');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-002', 'usb'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-002' AND tag = 'usb');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-004', 'running'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-004' AND tag = 'running');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-004', 'athletic'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-004' AND tag = 'athletic');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-004', 'gift'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-004' AND tag = 'gift');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-005', 'coffee'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-005' AND tag = 'coffee');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-005', 'kitchen'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-005' AND tag = 'kitchen');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-005', 'ritual'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-005' AND tag = 'ritual');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-007', 'travel'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-007' AND tag = 'travel');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-007', 'power'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-007' AND tag = 'power');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-007', 'accessory'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-007' AND tag = 'accessory');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-008', 'apparel'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-008' AND tag = 'apparel');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-008', 'gift'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-008' AND tag = 'gift');
INSERT INTO product_tags (product_id, tag)
SELECT 'PRD-008', 'running'
WHERE NOT EXISTS (SELECT 1 FROM product_tags WHERE product_id = 'PRD-008' AND tag = 'running');
