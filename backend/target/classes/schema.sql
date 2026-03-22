-- 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id INTEGER PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50),
    avatar VARCHAR(255),
    role VARCHAR(20) DEFAULT 'admin',
    status INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 会员等级表
CREATE TABLE IF NOT EXISTS member_level (
    id INTEGER PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    discount DECIMAL(3,2) DEFAULT 1.00,
    min_points INTEGER DEFAULT 0,
    description VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY,
    openid VARCHAR(100) UNIQUE,
    nickname VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    gender INTEGER DEFAULT 0,
    member_level_id INTEGER DEFAULT 1737800000000000001,
    points INTEGER DEFAULT 0,
    balance DECIMAL(10,2) DEFAULT 0.00,
    status INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_level_id) REFERENCES member_level(id)
);

-- 包间表
CREATE TABLE IF NOT EXISTS room (
    id INTEGER PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(20) NOT NULL,
    hourly_rate DECIMAL(10,2) NOT NULL,
    capacity INTEGER DEFAULT 4,
    status VARCHAR(20) DEFAULT 'available',
    image VARCHAR(255),
    description VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock INTEGER NOT NULL DEFAULT 0,
    status INTEGER DEFAULT 1,
    image VARCHAR(255),
    description VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 预约表
CREATE TABLE IF NOT EXISTS reservation (
    id INTEGER PRIMARY KEY,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'pending',
    remark VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (room_id) REFERENCES room(id)
);

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id INTEGER PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id INTEGER NOT NULL,
    room_id INTEGER NOT NULL,
    reservation_id INTEGER,
    start_time DATETIME,
    end_time DATETIME,
    duration INTEGER DEFAULT 0,
    amount DECIMAL(10,2) DEFAULT 0.00,
    discount DECIMAL(3,2) DEFAULT 1.00,
    final_amount DECIMAL(10,2) DEFAULT 0.00,
    payment_status VARCHAR(20) DEFAULT 'unpaid',
    payment_method VARCHAR(20),
    status VARCHAR(20) DEFAULT 'pending',
    remark VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (room_id) REFERENCES room(id),
    FOREIGN KEY (reservation_id) REFERENCES reservation(id)
);

-- 订单商品明细表
CREATE TABLE IF NOT EXISTS order_item (
    id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    quantity INTEGER NOT NULL DEFAULT 1,
    amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- 商品库存流水表
CREATE TABLE IF NOT EXISTS product_stock_log (
    id INTEGER PRIMARY KEY,
    product_id INTEGER NOT NULL,
    change_type VARCHAR(30) NOT NULL,
    change_quantity INTEGER NOT NULL,
    before_stock INTEGER NOT NULL DEFAULT 0,
    after_stock INTEGER NOT NULL DEFAULT 0,
    source_type VARCHAR(30),
    source_id INTEGER,
    remark VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- 初始化会员等级数据（使用固定长整型 ID）
INSERT OR IGNORE INTO member_level (id, name, discount, min_points, description) VALUES
(1737800000000000001, '普通会员', 1.00, 0, '普通会员，无折扣'),
(1737800000000000002, '银卡会员', 0.95, 100, '银卡会员，95折'),
(1737800000000000003, '金卡会员', 0.90, 500, '金卡会员，9折'),
(1737800000000000004, '钻石会员', 0.85, 1000, '钻石会员，85折');

-- 初始化管理员账号 (密码: admin123)
INSERT OR IGNORE INTO admin (id, username, password, name, role) VALUES
(1737800000000000001, 'admin', '0192023a7bbd73250516f069df18b500', '超级管理员', 'super_admin');

-- 初始化包间数据
INSERT OR IGNORE INTO room (id, name, type, hourly_rate, capacity, status, description) VALUES
(1737800000000000001, '包间A01', 'mahjong', 30.00, 4, 'available', '标准麻将房'),
(1737800000000000002, '包间A02', 'mahjong', 30.00, 4, 'available', '标准麻将房'),
(1737800000000000003, '包间B01', 'poker', 25.00, 6, 'available', '棋牌娱乐房'),
(1737800000000000004, '包间B02', 'poker', 25.00, 6, 'available', '棋牌娱乐房'),
(1737800000000000005, '豪华包间C01', 'vip', 50.00, 8, 'available', 'VIP豪华包间');

-- 初始化商品数据
INSERT OR IGNORE INTO product (id, name, category, price, stock, status, description) VALUES
(1737800000000001001, '可乐', '饮料', 6.00, 80, 1, '冰镇可乐'),
(1737800000000001002, '雪碧', '饮料', 6.00, 80, 1, '冰镇雪碧'),
(1737800000000001003, '矿泉水', '饮料', 3.00, 120, 1, '550ml 瓶装水'),
(1737800000000001004, '瓜子', '零食', 12.00, 60, 1, '原味瓜子'),
(1737800000000001005, '花生', '零食', 10.00, 60, 1, '卤味花生'),
(1737800000000001006, '方便面', '速食', 8.00, 40, 1, '桶装方便面');

-- 修复历史数据 created_at/updated_at 为空（避免统计口径为 0）
UPDATE user
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;

UPDATE reservation
SET created_at = COALESCE(created_at, datetime(replace(start_time, 'T', ' ')), CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, datetime(replace(end_time, 'T', ' ')), CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;

UPDATE orders
SET created_at = COALESCE(created_at, datetime(replace(start_time, 'T', ' ')), CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, datetime(replace(end_time, 'T', ' ')), CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;

UPDATE product
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;

UPDATE order_item
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;

UPDATE product_stock_log
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL OR updated_at IS NULL;
