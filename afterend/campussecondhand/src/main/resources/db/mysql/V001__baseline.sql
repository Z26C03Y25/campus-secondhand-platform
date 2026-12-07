CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(64) NOT NULL UNIQUE,
  email VARCHAR(255) UNIQUE, password VARCHAR(255) NOT NULL, phone VARCHAR(32),
  avatar TEXT, status INT DEFAULT 1, role INT DEFAULT 0,
  created_time TIMESTAMP, updated_time TIMESTAMP, deleted INT DEFAULT 0
);
CREATE TABLE IF NOT EXISTS categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,
  description TEXT, parent_id BIGINT, icon VARCHAR(255),
  sort_order INT DEFAULT 0, status INT DEFAULT 1, created_time TIMESTAMP, updated_time TIMESTAMP
);
CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, title VARCHAR(255) NOT NULL,
  description TEXT, price DECIMAL(12,2) NOT NULL, original_price DECIMAL(12,2),
  category VARCHAR(100), `condition` VARCHAR(100), images TEXT,
  view_count INT DEFAULT 0, status INT DEFAULT 0,
  created_time TIMESTAMP, updated_time TIMESTAMP, sold_time TIMESTAMP
);
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, order_no VARCHAR(100) UNIQUE,
  buyer_id BIGINT NOT NULL, seller_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  price DECIMAL(12,2) NOT NULL, status INT DEFAULT 0, payment_method VARCHAR(100),
  transaction_id VARCHAR(100), created_time TIMESTAMP, updated_time TIMESTAMP,
  paid_time TIMESTAMP, completed_time TIMESTAMP
);
CREATE TABLE IF NOT EXISTS messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, sender_id BIGINT NOT NULL,
  receiver_id BIGINT NOT NULL, product_id BIGINT, content TEXT,
  is_read INT DEFAULT 0, created_time TIMESTAMP
);
CREATE TABLE IF NOT EXISTS favorites (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL, created_time TIMESTAMP, UNIQUE (user_id, product_id)
);
INSERT INTO categories (name, sort_order)
SELECT '教材书籍', 1 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '教材书籍');
INSERT INTO categories (name, sort_order)
SELECT '数码产品', 2 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '数码产品');
INSERT INTO categories (name, sort_order)
SELECT '生活用品', 3 WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = '生活用品');
