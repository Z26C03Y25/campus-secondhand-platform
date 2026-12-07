SET @product_tags_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'products' AND column_name = 'tags'),
    'SELECT 1', 'ALTER TABLE products ADD COLUMN tags VARCHAR(160)'
);
PREPARE product_tags_change FROM @product_tags_sql;
EXECUTE product_tags_change;
DEALLOCATE PREPARE product_tags_change;
