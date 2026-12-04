ALTER TABLE product ADD COLUMN name VARCHAR(100);

UPDATE product
SET name = 'Producto-' || id
WHERE name IS NULL OR BTRIM(name) = '';

ALTER TABLE product ALTER COLUMN name SET NOT NULL;
ALTER TABLE product RENAME COLUMN cantidad TO stock;

UPDATE product SET stock = 0 WHERE stock IS NULL;
ALTER TABLE product ALTER COLUMN stock SET DEFAULT 0;
ALTER TABLE product ALTER COLUMN stock SET NOT NULL;

CREATE UNIQUE INDEX ux_product_name_lower ON product (LOWER(name));
