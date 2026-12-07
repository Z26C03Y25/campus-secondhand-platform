SET @logical_delete_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'categories' AND column_name = 'deleted'),
    'SELECT 1', 'ALTER TABLE categories ADD COLUMN deleted INT NOT NULL DEFAULT 0'
);
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;

SET @logical_delete_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'products' AND column_name = 'deleted'),
    'SELECT 1', 'ALTER TABLE products ADD COLUMN deleted INT NOT NULL DEFAULT 0'
);
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;

SET @logical_delete_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'orders' AND column_name = 'deleted'),
    'SELECT 1', 'ALTER TABLE orders ADD COLUMN deleted INT NOT NULL DEFAULT 0'
);
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;

SET @logical_delete_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'messages' AND column_name = 'deleted'),
    'SELECT 1', 'ALTER TABLE messages ADD COLUMN deleted INT NOT NULL DEFAULT 0'
);
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;

SET @logical_delete_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'favorites' AND column_name = 'deleted'),
    'SELECT 1', 'ALTER TABLE favorites ADD COLUMN deleted INT NOT NULL DEFAULT 0'
);
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;

CREATE TRIGGER IF NOT EXISTS guard_delete_users
BEFORE DELETE ON users FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for users';

CREATE TRIGGER IF NOT EXISTS guard_delete_categories
BEFORE DELETE ON categories FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for categories';

CREATE TRIGGER IF NOT EXISTS guard_delete_products
BEFORE DELETE ON products FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for products';

CREATE TRIGGER IF NOT EXISTS guard_delete_orders
BEFORE DELETE ON orders FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for orders';

CREATE TRIGGER IF NOT EXISTS guard_delete_messages
BEFORE DELETE ON messages FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for messages';

CREATE TRIGGER IF NOT EXISTS guard_delete_favorites
BEFORE DELETE ON favorites FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for favorites';

CREATE TRIGGER IF NOT EXISTS guard_delete_product_views
BEFORE DELETE ON product_views FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for product_views';

CREATE TRIGGER IF NOT EXISTS guard_delete_seller_reviews
BEFORE DELETE ON seller_reviews FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for seller_reviews';

CREATE TRIGGER IF NOT EXISTS guard_delete_buyer_reviews
BEFORE DELETE ON buyer_reviews FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for buyer_reviews';

CREATE TRIGGER IF NOT EXISTS guard_delete_announcements
BEFORE DELETE ON announcements FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for announcements';

CREATE TRIGGER IF NOT EXISTS guard_delete_campus_verifications
BEFORE DELETE ON campus_verifications FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for campus_verifications';

CREATE TRIGGER IF NOT EXISTS guard_delete_product_reports
BEFORE DELETE ON product_reports FOR EACH ROW
SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Physical deletion is disabled for product_reports';

-- The Compose MySQL image grants database-wide privileges to this account on first boot.
SET @campus_db = CONCAT('`', REPLACE(DATABASE(), '`', '``'), '`.*');
SET @campus_app_needs_restriction = EXISTS (
    SELECT 1 FROM information_schema.schema_privileges
    WHERE table_schema = DATABASE() AND grantee = CONCAT(QUOTE('campus_app'), '@', QUOTE('%'))
      AND privilege_type NOT IN ('SELECT', 'INSERT', 'UPDATE')
);
SET @logical_delete_sql = IF(@campus_app_needs_restriction,
    CONCAT('REVOKE ALL PRIVILEGES ON ', @campus_db, ' FROM ''campus_app''@''%'''), 'SELECT 1');
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;
SET @logical_delete_sql = IF(@campus_app_needs_restriction,
    CONCAT('GRANT SELECT, INSERT, UPDATE ON ', @campus_db, ' TO ''campus_app''@''%'''), 'SELECT 1');
PREPARE logical_delete_change FROM @logical_delete_sql;
EXECUTE logical_delete_change;
DEALLOCATE PREPARE logical_delete_change;
