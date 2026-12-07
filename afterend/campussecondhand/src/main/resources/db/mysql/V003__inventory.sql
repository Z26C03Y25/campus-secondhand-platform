SET @inventory_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'orders' AND column_name = 'quantity'),
    'SELECT 1', 'ALTER TABLE orders ADD COLUMN quantity INT NOT NULL DEFAULT 1'
);
PREPARE inventory_change FROM @inventory_sql;
EXECUTE inventory_change;
DEALLOCATE PREPARE inventory_change;

SET @inventory_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'products' AND column_name = 'stock'),
    'SELECT 1', 'ALTER TABLE products ADD COLUMN stock INT NULL'
);
PREPARE inventory_change FROM @inventory_sql;
EXECUTE inventory_change;
DEALLOCATE PREPARE inventory_change;

UPDATE products p
LEFT JOIN (
    SELECT product_id, MAX(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS pending
    FROM orders
    WHERE status IN (0, 1, 2, 3)
    GROUP BY product_id
) reserved ON reserved.product_id = p.id
SET p.stock = CASE WHEN p.status IN (1, 3) OR reserved.product_id IS NOT NULL THEN 0 ELSE 1 END,
    p.status = CASE WHEN p.status = 0 AND reserved.product_id IS NOT NULL
                    THEN CASE WHEN reserved.pending = 1 THEN 3 ELSE 1 END ELSE p.status END
WHERE p.stock IS NULL;

SET @inventory_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'products'
              AND column_name = 'stock' AND is_nullable = 'YES'),
    'ALTER TABLE products MODIFY COLUMN stock INT NOT NULL DEFAULT 1', 'SELECT 1'
);
PREPARE inventory_change FROM @inventory_sql;
EXECUTE inventory_change;
DEALLOCATE PREPARE inventory_change;
