CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(64) NOT NULL UNIQUE,
  email VARCHAR(255) UNIQUE, password VARCHAR(255) NOT NULL, phone VARCHAR(32),
  avatar TEXT, status INT DEFAULT 1, role INT DEFAULT 0,
  created_time TIMESTAMP, updated_time TIMESTAMP, deleted INT DEFAULT 0
);
CREATE TABLE categories (
  deleted INT NOT NULL DEFAULT 0,
  id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,
  description TEXT, parent_id BIGINT, icon VARCHAR(255),
  sort_order INT DEFAULT 0, status INT DEFAULT 1, created_time TIMESTAMP, updated_time TIMESTAMP
);
CREATE TABLE products (
  deleted INT NOT NULL DEFAULT 0,
  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, title VARCHAR(255) NOT NULL,
  description TEXT, price DECIMAL(12,2) NOT NULL, original_price DECIMAL(12,2),
  category VARCHAR(100), `condition` VARCHAR(100), images TEXT, tags VARCHAR(160),
  view_count INT DEFAULT 0, status INT DEFAULT 0, stock INT NOT NULL DEFAULT 1,
  created_time TIMESTAMP, updated_time TIMESTAMP, sold_time TIMESTAMP
);
CREATE TABLE orders (
  deleted INT NOT NULL DEFAULT 0,
  id BIGINT AUTO_INCREMENT PRIMARY KEY, order_no VARCHAR(100) UNIQUE,
  buyer_id BIGINT NOT NULL, seller_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  price DECIMAL(12,2) NOT NULL, quantity INT NOT NULL DEFAULT 1, status INT DEFAULT 0, payment_method VARCHAR(100),
  transaction_id VARCHAR(100), created_time TIMESTAMP, updated_time TIMESTAMP,
  paid_time TIMESTAMP, completed_time TIMESTAMP
);
CREATE TABLE campus_verifications (
    user_id BIGINT PRIMARY KEY, evidence VARCHAR(160) NOT NULL, status INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE product_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, reporter_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
    reason VARCHAR(500) NOT NULL, automatic BOOLEAN NOT NULL DEFAULT FALSE, status INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE (reporter_id, product_id, automatic)
);
CREATE TABLE announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(100) NOT NULL, body VARCHAR(1000) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE buyer_reviews (
  order_id BIGINT PRIMARY KEY, rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment VARCHAR(500) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE seller_reviews (
  order_id BIGINT PRIMARY KEY, rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment VARCHAR(500) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE messages (
  deleted INT NOT NULL DEFAULT 0,
  id BIGINT AUTO_INCREMENT PRIMARY KEY, sender_id BIGINT NOT NULL,
  receiver_id BIGINT NOT NULL, product_id BIGINT, content TEXT,
  is_read INT DEFAULT 0, created_time TIMESTAMP
);
CREATE TABLE favorites (
  deleted INT NOT NULL DEFAULT 0,
  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL, created_time TIMESTAMP, UNIQUE (user_id, product_id)
);
CREATE TABLE product_views (
  user_id BIGINT NOT NULL, product_id BIGINT NOT NULL, viewed_at TIMESTAMP(6) NOT NULL,
  PRIMARY KEY (user_id, product_id)
);
INSERT INTO categories (name, sort_order) VALUES ('教材书籍', 1), ('数码产品', 2), ('生活用品', 3);
