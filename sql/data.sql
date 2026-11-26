-- ============================================================
-- 初始化数据（演示账号）
-- 管理员 admin / admin123
-- 商家   merchant / 123456
-- 用户   student / 123456
-- ============================================================
USE `2024011358`;

INSERT INTO users (username, password, name, phone, email, city, gender, bank_account, role, status, merchant_level, balance, points)
VALUES
('admin',    '$2b$10$1Zt.uG5xd569THeE2Hf/7.btn8fz69gsLeatYpi9NUhfGirppGhRS', '系统管理员', '13800000000', 'admin@school.edu.cn',   '杭州', 0, '6222000000000001', 3, 1, NULL, 0,    0),
('merchant', '$2b$10$pM9c6ukd6SsPn1buKppaW.078kxnqHXzF3MtcTeVrTEKl64.c.7q.', '李同学',     '13800000001', 'merchant@school.edu.cn', '杭州', 1, '6222000000000002', 2, 1, 3,    0,    0),
('student',  '$2b$10$pM9c6ukd6SsPn1buKppaW.078kxnqHXzF3MtcTeVrTEKl64.c.7q.', '钱志涛',     '13800000002', 'student@school.edu.cn',  '杭州', 1, '6222000000000003', 1, 1, NULL, 1000, 150);

INSERT INTO categories (name, sort) VALUES
('教材书籍', 1),
('数码电子', 2),
('生活用品', 3),
('运动户外', 4);

INSERT INTO products (merchant_id, category_id, name, original_price, price, size, description, allow_bargain, stock, item_condition, status, sales_count)
VALUES
(2, 1, '高等数学(第七版)上册', 59.80, 20.00, '标准', '九成新，无笔记勾画，适合期末复习使用。', 1, 3, '九成新', 1, 0),
(2, 2, '罗技无线鼠标 M330', 109.00, 45.00, '标准', '使用半年，功能正常，附带接收器。', 1, 2, '八成新', 1, 0),
(2, 3, '宿舍床头台灯', 89.00, 30.00, '20cm', '三档调光，护眼暖光，毕业出。', 0, 5, '全新', 1, 0),
(2, 4, '捷安特折叠自行车', 899.00, 350.00, '20寸', '骑了一年，车况良好，可试骑。', 1, 1, '七成新', 1, 0),
(2, 2, '蓝牙降噪耳机', 299.00, 120.00, '标准', '主动降噪，续航正常，附充电线。', 1, 2, '九成新', 1, 0);

INSERT INTO product_images (product_id, image_url, sort) VALUES
(1, '/upload/demo-book.jpg', 0),
(2, '/upload/demo-mouse.jpg', 0),
(3, '/upload/demo-lamp.jpg', 0),
(4, '/upload/demo-bike.jpg', 0),
(5, '/upload/demo-earphone.jpg', 0);

INSERT INTO banners (title, image_url, sort, status) VALUES
('开学季二手好物', '/upload/demo-banner1.jpg', 1, 1),
('毕业季大甩卖',   '/upload/demo-banner2.jpg', 2, 1);
