-- ============================================================
-- 扩充演示数据：更多品类、商品、第二个商家、商家评价
-- 在已初始化数据库上增量执行（可重复执行，不会重复插入）
-- ============================================================
USE `2024011358`;

INSERT IGNORE INTO categories (id, name, sort) VALUES
(5, '服饰鞋包', 5),
(6, '图书文具', 6),
(7, '家电', 7),
(8, '美妆个护', 8),
(9, '乐器', 9),
(10, '宠物用品', 10);

INSERT IGNORE INTO users (id, username, password, name, phone, email, city, gender, bank_account, role, status, merchant_level, balance, points) VALUES
(100, 'merchant2', '$2b$10$pM9c6ukd6SsPn1buKppaW.078kxnqHXzF3MtcTeVrTEKl64.c.7q.', '数码小铺', '13800000003', 'merchant2@school.edu.cn', '杭州', 1, '6222000000000004', 2, 1, 2, 0, 0);

INSERT IGNORE INTO products (id, merchant_id, category_id, name, original_price, price, size, description, allow_bargain, stock, item_condition, status, sales_count) VALUES
(101, 2,   1, '线性代数辅导书',        45.00,   12.00, '16开',      '同济版配套辅导，少量笔记', 1, 4,  '九成新', 1, 8),
(102, 2,   1, '大学英语四级真题',      39.80,   10.00, '标准',      '近五年真题，含听力',       1, 6,  '八成新', 1, 20),
(103, 100, 1, '数据结构(C语言版)教材', 45.00,   18.00, '16开',      '严蔚敏版，书角轻微磨损',   0, 3,  '九成新', 1, 12),
(104, 100, 1, '考研数学复习全书',      69.00,   25.00, '16开',      '高数线代概率齐全，无笔记', 1, 2,  '八成新', 1, 5),
(105, 2,   2, 'iPad 2021 64G',         2499.00, 1350.00, '10.2英寸', '95新，电池健康，附原装充电器', 1, 1, '九成新', 1, 6),
(106, 100, 2, '机械键盘 87键',         299.00,  120.00, '87键',      '红轴，手感好，带键帽',     1, 3,  '九成新', 1, 15),
(107, 2,   2, '充电宝 20000mAh',       129.00,  45.00, '标准',      '双向快充，容量实在',       1, 5,  '八成新', 1, 22),
(108, 100, 2, '蓝牙音箱',              199.00,  65.00, '标准',      '音质不错，续航正常',       1, 4,  '九成新', 1, 9),
(109, 100, 2, '智能手环',              249.00,  90.00, '标准',      '心率监测，表带完好',       1, 3,  '九成新', 1, 11),
(110, 100, 2, '24寸显示器',            799.00,  320.00, '24英寸',   '1080P，无坏点',           1, 2,  '八成新', 1, 4),
(111, 2,   3, '宿舍收纳箱',            59.00,   15.00, '50L',       '加厚塑料，带盖',           1, 8,  '八成新', 1, 30),
(112, 2,   3, '电热水壶',              89.00,   30.00, '1.5L',      '烧水快，自动断电',         1, 4,  '九成新', 1, 18),
(113, 2,   3, '桌面加湿器',            69.00,   20.00, '300ml',     '静音，带小夜灯',           0, 6,  '全新',   1, 16),
(114, 2,   3, '衣架套装20个',          35.00,   8.00,  '标准',      '防滑衣架，未拆封',         0, 10, '全新',   1, 25),
(115, 2,   3, '静音小风扇',            49.00,   15.00, '标准',      '三档风速，宿舍可用',       1, 5,  '九成新', 1, 12),
(116, 100, 4, '斯伯丁篮球',            159.00,  60.00, '7号',       '室外用，气足',             1, 3,  '八成新', 1, 7),
(117, 100, 4, '羽毛球拍一对',          199.00,  70.00, '标准',      '碳素拍，含拍套',           1, 4,  '九成新', 1, 10),
(118, 2,   4, '瑜伽垫',                89.00,   25.00, '183x61cm',  '加厚防滑，未拆封',         0, 6,  '全新',   1, 14),
(119, 100, 4, '登山包 40L',            259.00,  90.00, '40L',       '多隔层，背负舒适',         1, 2,  '八成新', 1, 3),
(120, 2,   5, '羽绒服',                499.00,  150.00, 'M码',      '九成新，无破损',           1, 2,  '九成新', 1, 5),
(121, 2,   5, '帆布鞋 42码',           129.00,  40.00, '42码',      '经典款，清洗过',           1, 3,  '八成新', 1, 9),
(122, 100, 5, '双肩包',                189.00,  55.00, '均码',      '可放15.6寸电脑',           1, 4,  '九成新', 1, 13),
(123, 2,   6, '笔记本套装',            45.00,   12.00, 'A5',        '5本装，未拆封',            0, 12, '全新',   1, 28),
(124, 2,   6, '钢笔礼盒',              129.00,  45.00, '标准',      '含墨水，送礼合适',         1, 3,  '全新',   1, 6),
(125, 100, 7, '迷你电饭煲',            199.00,  60.00, '2L',        '宿舍可用，功能正常',       1, 3,  '九成新', 1, 8),
(126, 100, 7, '吹风机',                159.00,  50.00, '标准',      '大功率，恒温',             1, 4,  '八成新', 1, 11),
(127, 2,   8, '面膜10片(未开封)',      99.00,   35.00, '10片',      '日期新鲜，未拆封',         0, 5,  '全新',   1, 17),
(128, 100, 9, '尤克里里',              299.00,  100.00, '23寸',     '音准好，含琴包',           1, 2,  '九成新', 1, 4),
(129, 2,   10, '猫窝',                 89.00,   25.00, '中号',      '可拆洗，猫咪适用',         1, 3,  '九成新', 1, 7);

INSERT IGNORE INTO product_images (id, product_id, image_url, sort) VALUES
(101, 101, '/demo/p101.png', 0), (102, 102, '/demo/p102.png', 0),
(103, 103, '/demo/p103.png', 0), (104, 104, '/demo/p104.png', 0),
(105, 105, '/demo/p105.png', 0), (106, 106, '/demo/p106.png', 0),
(107, 107, '/demo/p107.png', 0), (108, 108, '/demo/p108.png', 0),
(109, 109, '/demo/p109.png', 0), (110, 110, '/demo/p110.png', 0),
(111, 111, '/demo/p111.png', 0), (112, 112, '/demo/p112.png', 0),
(113, 113, '/demo/p113.png', 0), (114, 114, '/demo/p114.png', 0),
(115, 115, '/demo/p115.png', 0), (116, 116, '/demo/p116.png', 0),
(117, 117, '/demo/p117.png', 0), (118, 118, '/demo/p118.png', 0),
(119, 119, '/demo/p119.png', 0), (120, 120, '/demo/p120.png', 0),
(121, 121, '/demo/p121.png', 0), (122, 122, '/demo/p122.png', 0),
(123, 123, '/demo/p123.png', 0), (124, 124, '/demo/p124.png', 0),
(125, 125, '/demo/p125.png', 0), (126, 126, '/demo/p126.png', 0),
(127, 127, '/demo/p127.png', 0), (128, 128, '/demo/p128.png', 0),
(129, 129, '/demo/p129.png', 0);

INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 2, 3, 5, '发货很快，沟通顺畅' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=2 AND content='发货很快，沟通顺畅');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 2, 3, 5, '价格实惠，物超所值' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=2 AND content='价格实惠，物超所值');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 2, 3, 4, '整体不错，值得推荐' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=2 AND content='整体不错，值得推荐');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 2, 3, 3, '包装一般，但东西没问题' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=2 AND content='包装一般，但东西没问题');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 100, 3, 5, '店家很热情，描述相符' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=100 AND content='店家很热情，描述相符');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 100, 3, 5, '商品成色很好' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=100 AND content='商品成色很好');
INSERT INTO merchant_reviews (merchant_id, user_id, rating, content)
SELECT 100, 3, 5, '推荐购买，会再来' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM merchant_reviews WHERE merchant_id=100 AND content='推荐购买，会再来');
