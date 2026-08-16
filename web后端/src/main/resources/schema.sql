CREATE DATABASE IF NOT EXISTS sales_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sales_system;

-- 商品分类表
CREATE TABLE IF NOT EXISTS category (
    category_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类主键',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT NULL COMMENT '上级分类ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户主键',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态(1启用,0禁用)',
    token VARCHAR(500) COMMENT '登录令牌',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    product_id VARCHAR(32) PRIMARY KEY COMMENT '商品主键',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    category_id BIGINT COMMENT '分类ID',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    cost_price DECIMAL(10,2) NOT NULL COMMENT '成本价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    product_img VARCHAR(500) COMMENT '商品图片URL',
    description TEXT COMMENT '商品描述',
    status TINYINT DEFAULT 1 COMMENT '状态(1上架,0下架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 客户表
CREATE TABLE IF NOT EXISTS customer (
    customer_id VARCHAR(32) PRIMARY KEY COMMENT '客户主键',
    customer_name VARCHAR(200) NOT NULL COMMENT '客户名称',
    contact VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(500) COMMENT '地址',
    level VARCHAR(20) DEFAULT '普通' COMMENT '客户等级',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_name (customer_name),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    order_id VARCHAR(32) PRIMARY KEY COMMENT '订单主键',
    customer_id VARCHAR(32) NOT NULL COMMENT '客户ID',
    user_id BIGINT NOT NULL COMMENT '操作员ID',
    order_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '订单金额',
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态(1已支付,0未支付)',
    order_status TINYINT DEFAULT 0 COMMENT '订单状态(0待确认,1已确认,2已发货,3已完成,4已取消)',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_user_id (user_id),
    INDEX idx_pay_status (pay_status),
    INDEX idx_order_status (order_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单项表
CREATE TABLE IF NOT EXISTS order_item (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单项主键',
    order_id VARCHAR(32) NOT NULL COMMENT '订单ID',
    product_id VARCHAR(32) NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    sub_total DECIMAL(12,2) NOT NULL COMMENT '小计',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 插入初始数据（密码为123456，明文存储，方便课程设计调试）
INSERT INTO sys_user (username, password, nickname, role, phone, status) VALUES 
('admin', '123456', '管理员', 'admin', '13800138000', 1),
('user', '123456', '普通用户', 'user', '13900139000', 1);

INSERT INTO category (category_name, parent_id) VALUES 
('电子产品', NULL),
('服装', NULL),
('食品', NULL),
('手机', 1),
('电脑', 1),
('男装', 2),
('女装', 2),
('零食', 3),
('饮料', 3);

INSERT INTO product (product_id, product_name, category_id, price, cost_price, stock, description, status) VALUES 
('p001', 'iPhone 15 Pro', 4, 8999.00, 7500.00, 100, '苹果最新款手机', 1),
('p002', 'MacBook Pro', 5, 14999.00, 12000.00, 50, '苹果笔记本电脑', 1),
('p003', '纯棉T恤', 6, 99.00, 50.00, 500, '舒适透气纯棉面料', 1),
('p004', '牛仔裤', 6, 199.00, 100.00, 300, '经典牛仔面料', 1),
('p005', '薯片', 8, 15.00, 8.00, 1000, '香脆可口', 1),
('p006', '可乐', 9, 3.50, 2.00, 2000, '碳酸饮料', 1);

INSERT INTO customer (customer_id, customer_name, contact, phone, email, address, level) VALUES 
('c001', '张三', '张三', '13800138001', 'zhangsan@test.com', '北京市朝阳区', 'VIP'),
('c002', '李四', '李四', '13800138002', 'lisi@test.com', '上海市浦东新区', '普通'),
('c003', '王五', '王五', '13800138003', 'wangwu@test.com', '广州市天河区', 'SVIP'),
('c004', '赵六', '赵六', '13800138004', 'zhaoliu@test.com', '深圳市南山区', '普通');

INSERT INTO `order` (order_id, customer_id, user_id, total_amount, pay_status, order_status, remark) VALUES 
('o001', 'c001', 1, 8999.00, 1, 3, '已完成订单'),
('o002', 'c002', 1, 298.00, 0, 0, '待确认'),
('o003', 'c003', 2, 150.00, 1, 2, '已发货'),
('o004', 'c004', 1, 14999.00, 1, 1, '已确认');

INSERT INTO order_item (order_id, product_id, product_name, unit_price, quantity, sub_total) VALUES 
('o001', 'p001', 'iPhone 15 Pro', 8999.00, 1, 8999.00),
('o002', 'p003', '纯棉T恤', 99.00, 2, 198.00),
('o002', 'p004', '牛仔裤', 199.00, 1, 199.00),
('o003', 'p005', '薯片', 15.00, 10, 150.00),
('o004', 'p002', 'MacBook Pro', 14999.00, 1, 14999.00);