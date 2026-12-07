CREATE TABLE IF NOT EXISTS seller_reviews (
    order_id BIGINT NOT NULL PRIMARY KEY,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

SET @seller_history_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.statistics
            WHERE table_schema = DATABASE() AND table_name = 'orders'
              AND index_name = 'idx_orders_seller_completed'),
    'SELECT 1', 'CREATE INDEX idx_orders_seller_completed ON orders (seller_id, status, completed_time, id)'
);
PREPARE seller_history_change FROM @seller_history_sql;
EXECUTE seller_history_change;
DEALLOCATE PREPARE seller_history_change;
