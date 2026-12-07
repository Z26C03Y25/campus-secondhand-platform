-- Synthetic acceptance data. This script is scoped to the test database.
USE campus_secondhand_test;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS simulated_user_activity (
    user_id BIGINT NOT NULL,
    activity_date DATE NOT NULL,
    event_type VARCHAR(16) NOT NULL,
    event_count INT NOT NULL,
    PRIMARY KEY (user_id, activity_date, event_type)
);

CREATE TEMPORARY TABLE fixture_numbers (n INT PRIMARY KEY);
INSERT INTO fixture_numbers (n)
WITH RECURSIVE seq AS (
    SELECT 1 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 240
)
SELECT n FROM seq;

START TRANSACTION;
INSERT INTO users (username, email, password, status, role, created_time, updated_time, deleted)
SELECT CONCAT('fixture_student_', LPAD(n, 3, '0')),
       CONCAT('fixture.student.', n, '@example.test'),
       CONCAT('fixture-disabled-', UUID()), 1, 0,
       NOW() - INTERVAL (20 + MOD(n * 11, 115)) DAY, NOW(), 0
FROM fixture_numbers
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = CONCAT('fixture_student_', LPAD(n, 3, '0'))
);

INSERT INTO products (user_id, title, description, price, original_price, category,
                      `condition`, view_count, status, created_time, updated_time, sold_time)
SELECT seller.id,
       CONCAT(ELT(MOD(n - 1, 12) + 1, '高等数学教材', '机械键盘', '宿舍收纳箱', '羽毛球拍',
                  '校园自行车', '帆布双肩包', '英语四级词汇书', '有线耳机',
                  '护眼台灯', '瑜伽垫', '自行车头盔', '运动外套'), ' · 验收样本 ', LPAD(n, 3, '0')),
       ELT(MOD(n, 4) + 1, '自用闲置，校内当面验货，可约图书馆交接。',
           '正常使用，有轻微使用痕迹，校内自提。', '毕业整理闲置，交易前可确认细节。',
           '功能正常，配件情况可通过站内消息确认。'),
       8 + MOD(n * 13, 80) + IF(MOD(n - 1, 12) = 4, 110, 0),
       (8 + MOD(n * 13, 80) + IF(MOD(n - 1, 12) = 4, 110, 0)) * 1.65,
       ELT(MOD(n - 1, 6) + 1, 'books', 'electronics', 'living', 'gaming', 'transport', 'clothing'),
       ELT(MOD(n, 3) + 1, '八成新', '九成新', '轻微使用痕迹'),
       4 + MOD(n * 37, 163), CASE WHEN n <= 32 THEN 1 WHEN n <= 50 THEN 3 ELSE 0 END,
       NOW() - INTERVAL (5 + MOD(n * 7, 24)) DAY, NOW(),
       IF(n <= 32, NOW() - INTERVAL MOD(n, 4) DAY, NULL)
FROM fixture_numbers
JOIN users seller ON seller.username = CONCAT('fixture_student_', LPAD(1 + MOD(n * 7, 168), 3, '0'))
WHERE n <= 160 AND NOT EXISTS (
    SELECT 1 FROM products WHERE title LIKE CONCAT('% · 验收样本 ', LPAD(n, 3, '0'))
);

INSERT INTO orders (order_no, buyer_id, seller_id, product_id, price, status,
                    payment_method, created_time, updated_time, completed_time)
SELECT CONCAT('FIXTURE-ORDER-', LPAD(n, 3, '0')), buyer.id, p.user_id, p.id, p.price,
       IF(n <= 32, 3, 0), 'OFFLINE_FIXTURE',
       NOW() - INTERVAL (4 + MOD(n, 3)) DAY, NOW(), p.sold_time
FROM fixture_numbers
JOIN products p ON p.title LIKE CONCAT('% · 验收样本 ', LPAD(n, 3, '0'))
JOIN users buyer ON buyer.username = CONCAT('fixture_student_', LPAD(169 + MOD(n * 5, 72), 3, '0'))
WHERE n <= 50 AND NOT EXISTS (
    SELECT 1 FROM orders WHERE order_no = CONCAT('FIXTURE-ORDER-', LPAD(n, 3, '0'))
);

INSERT IGNORE INTO favorites (user_id, product_id, created_time)
SELECT u.id, p.id, NOW() - INTERVAL MOD(n, 7) DAY
FROM fixture_numbers
CROSS JOIN (SELECT 0 AS offset_idx UNION ALL SELECT 1) offsets
JOIN users u ON u.username = CONCAT('fixture_student_', LPAD(n, 3, '0'))
JOIN products p ON p.title LIKE CONCAT('% · 验收样本 ', LPAD(51 + MOD(n * 19 + offsets.offset_idx * 31, 110), 3, '0'))
WHERE n <= 135 AND u.id <> p.user_id;

INSERT IGNORE INTO simulated_user_activity (user_id, activity_date, event_type, event_count)
SELECT u.id, CURRENT_DATE - INTERVAL day_offset DAY, 'browse', 1 + MOD(n * 7 + day_offset, 11)
FROM fixture_numbers
CROSS JOIN (SELECT 0 AS day_offset UNION ALL SELECT 1 UNION ALL SELECT 2
            UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) days
JOIN users u ON u.username = CONCAT('fixture_student_', LPAD(n, 3, '0'))
WHERE MOD(n + day_offset * 17 - 1, 240) < 200 - MOD(day_offset * 13, 43);
COMMIT;

SELECT activity_date, COUNT(DISTINCT user_id) AS simulated_dau
FROM simulated_user_activity
WHERE activity_date >= CURRENT_DATE - INTERVAL 6 DAY
GROUP BY activity_date ORDER BY activity_date;
DROP TEMPORARY TABLE fixture_numbers;
