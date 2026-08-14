-- =====================================================
-- 灯笼鱼商城 数据库初始化脚本
-- 数据库名: agent_demo(与 application.yml 保持一致)
-- 执行方式: mysql -uroot -p < init.sql
-- =====================================================

CREATE DATABASE IF NOT EXISTS agent_demo DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE agent_demo;

-- ---------- 用户表 ----------
CREATE TABLE IF NOT EXISTS `user` (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_name VARCHAR(50) COMMENT '姓名',
  user_username VARCHAR(20) NOT NULL UNIQUE COMMENT '登录用户名',
  user_phone VARCHAR(20) COMMENT '联系电话',
  user_password VARCHAR(100) COMMENT '密码',
  user_address VARCHAR(200) COMMENT '收货地址',
  user_create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  user_update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表' DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------- 商品表 ----------
CREATE TABLE IF NOT EXISTS store (
  store_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  store_name VARCHAR(100) NOT NULL COMMENT '商品名',
  store_price DECIMAL(10,2) NOT NULL COMMENT '价格',
  store_stock INT NOT NULL DEFAULT 0 COMMENT '库存',
  store_category VARCHAR(50) COMMENT '分类',
  store_description TEXT COMMENT '描述',
  store_status TINYINT DEFAULT 1 COMMENT '1上架 0下架',
  store_create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  store_update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='商品表' DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------- 订单表 ----------
CREATE TABLE IF NOT EXISTS `order` (
  order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
  order_user_id BIGINT NOT NULL COMMENT '下单用户(外键 user.user_id)',
  order_total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总额',
  order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PAID/SHIPPED/COMPLETED/CANCELLED',
  order_address VARCHAR(200) COMMENT '收货地址',
  order_create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  order_update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user (order_user_id)
) COMMENT='订单表' DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------- 订单明细表 ----------
CREATE TABLE IF NOT EXISTS order_item (
  order_item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_item_order_id BIGINT NOT NULL COMMENT '所属订单(外键 order.order_id)',
  order_item_product_id BIGINT NOT NULL COMMENT '商品(外键 store.store_id)',
  order_item_product_name VARCHAR(100) NOT NULL COMMENT '商品名快照',
  order_item_price DECIMAL(10,2) NOT NULL COMMENT '下单时价格快照',
  order_item_count INT NOT NULL COMMENT '数量',
  order_item_create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_order (order_item_order_id)
) COMMENT='订单明细表' DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------- 种子数据:测试用户 ----------
INSERT INTO `user` (user_name, user_username, user_password, user_phone, user_address)
VALUES ('张三', '13800001111', '123456', '13800001111', '北京市海淀区中关村1号');

-- ---------- 种子数据:30 件商品(全上架) ----------
INSERT INTO store (store_name, store_price, store_stock, store_category, store_description, store_status) VALUES
('华为 Mate 70 Pro 512G',      6999.00,  50,  '手机',     '麒麟芯片,卫星通信,鸿蒙系统', 1),
('小米 15 Ultra 512G',         6499.00,  80,  '手机',     '徕卡四摄,骁龙旗舰', 1),
('Apple iPhone 16 Pro 256G',  7999.00,  60,  '手机',     'A18 Pro 芯片,钛金属机身', 1),
('vivo X200 Pro 512G',        5999.00,  70,  '手机',     '蔡司影像,6000mAh大电池', 1),
('OPPO Find X8 Pro',          5499.00,  90,  '手机',     '双潜望长焦,哈苏影像', 1),
('荣耀 Magic7 Pro',            5699.00,  45,  '手机',     '鹰眼相机,青海湖电池', 1),
('联想拯救者 Y9000P 游戏本',    8999.00,  30,  '电脑',     'i9 + RTX4060,电竞屏', 1),
('Apple MacBook Air M4',     7999.00,  40,  '电脑',     'M4 芯片,18小时续航', 1),
('华为 MateBook X Pro 2026',  9999.00,  25,  '电脑',     '3.1K触控屏,超轻薄旗舰', 1),
('惠普暗影精灵10',             7499.00,  35,  '电脑',     'i7 + RTX4070,240Hz高刷', 1),
('戴尔 XPS 13 Plus',          8999.00,  20,  '电脑',     '零边框设计,OLED屏', 1),
('索尼 WH-1000XM5 降噪耳机',   2399.00, 120,  '数码配件', '顶级主动降噪,30小时续航', 1),
('小米手环 9 Pro',             399.00,  500,  '数码配件', 'AMOLED大屏,血氧监测', 1),
('Apple AirPods Pro 3',      1899.00, 150,  '数码配件', '自适应降噪,空间音频', 1),
('倍思 65W 氮化镓充电器',       89.00, 1000,  '数码配件', '三口快充,小巧便携', 1),
('闪迪 1TB 移动固态硬盘',       599.00, 200,  '数码配件', 'USB3.2,1050MB/s', 1),
('美的 1.5匹 变频空调',        2499.00,  25,  '家电',     '一级能效,静音低至18分贝', 1),
('戴森 V12 吸尘器',           3690.00,  20,  '家电',     '激光探测,60分钟续航', 1),
('海尔 465L 十字对开门冰箱',    3499.00,  18,  '家电',     '一级能效,风冷无霜', 1),
('小米 65英寸 MiniLED 电视',   4299.00,  30,  '家电',     '144Hz高刷,MiniLED', 1),
('九阳 破壁机 免洗款',          699.00,  80,  '家电',     '自动清洗,静音降噪', 1),
('安踏 缓震跑鞋 男款',          499.00, 300,  '运动户外', '氮科技中底,轻量缓震', 1),
('李宁 篮球鞋 韦德之道12',      899.00, 150,  '运动户外', '䨻科技缓震,实战耐磨', 1),
('耐克 Air Zoom Pegasus 41', 799.00, 180,  '运动户外', 'Zoom Air气垫,回弹缓震', 1),
('迪卡侬 露营帐篷 3-4人',       599.00,  60,  '运动户外', '速开免搭,防暴雨', 1),
('三只松鼠 坚果大礼包',        129.00, 800,  '食品',     '每日坚果30包礼盒', 1),
('蒙牛 特仑苏纯牛奶 250ml×12', 68.00, 1000,  '食品',     '4.0g优质乳蛋白', 1),
('农夫山泉 茶π 500ml×15',      45.00, 600,  '食品',     '果茶混合装,低糖', 1),
('兰蔻 小黑瓶精华 100ml',     1290.00,  40,  '美妆个护', '肌底修护,淡化细纹', 1),
('飞利浦 电动牙刷 HX9911',     499.00, 120,  '美妆个护', '声波震动,5种模式', 1);
