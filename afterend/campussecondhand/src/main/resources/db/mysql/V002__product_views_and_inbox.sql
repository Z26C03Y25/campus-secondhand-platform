CREATE TABLE IF NOT EXISTS product_views (
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    viewed_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (user_id, product_id),
    KEY idx_product_views_recent (user_id, viewed_at)
);

SET @inbox_index_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.statistics
            WHERE table_schema = DATABASE() AND table_name = 'messages'
              AND index_name = 'idx_messages_sender_receiver'),
    'SELECT 1',
    'CREATE INDEX idx_messages_sender_receiver ON messages (sender_id, receiver_id, id)'
);
PREPARE inbox_index FROM @inbox_index_sql;
EXECUTE inbox_index;
DEALLOCATE PREPARE inbox_index;

SET @inbox_index_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.statistics
            WHERE table_schema = DATABASE() AND table_name = 'messages'
              AND index_name = 'idx_messages_receiver_sender'),
    'SELECT 1',
    'CREATE INDEX idx_messages_receiver_sender ON messages (receiver_id, sender_id, id)'
);
PREPARE inbox_index FROM @inbox_index_sql;
EXECUTE inbox_index;
DEALLOCATE PREPARE inbox_index;
