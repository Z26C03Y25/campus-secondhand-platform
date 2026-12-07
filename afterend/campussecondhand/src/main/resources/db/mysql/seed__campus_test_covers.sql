-- Generated example photos for fixture products only.
USE campus_secondhand_test;
SET NAMES utf8mb4;

UPDATE products AS p
JOIN users AS seller ON seller.id = p.user_id
SET p.images = CONCAT('/fixture-covers/',
    CASE SUBSTRING_INDEX(p.title, ' · 验收样本 ', 1)
        WHEN '高等数学教材' THEN 'math-textbook'
        WHEN '机械键盘' THEN 'keyboard'
        WHEN '宿舍收纳箱' THEN 'storage-box'
        WHEN '羽毛球拍' THEN 'badminton'
        WHEN '校园自行车' THEN 'bicycle'
        WHEN '帆布双肩包' THEN 'backpack'
        WHEN '英语四级词汇书' THEN 'english-book'
        WHEN '有线耳机' THEN 'earphones'
        WHEN '护眼台灯' THEN 'desk-lamp'
        WHEN '瑜伽垫' THEN 'yoga-mat'
        WHEN '自行车头盔' THEN 'helmet'
        WHEN '运动外套' THEN 'jacket'
    END, '.jpg')
WHERE REGEXP_LIKE(seller.username, '^fixture_student_[0-9]{3}$')
  AND REGEXP_LIKE(p.title,
      '^(高等数学教材|机械键盘|宿舍收纳箱|羽毛球拍|校园自行车|帆布双肩包|英语四级词汇书|有线耳机|护眼台灯|瑜伽垫|自行车头盔|运动外套) · 验收样本 [0-9]{3}$')
  AND CAST(RIGHT(p.title, 3) AS UNSIGNED) BETWEEN 1 AND 160
  AND (p.images IS NULL OR TRIM(p.images) = '');

SELECT ROW_COUNT() AS covers_added;
