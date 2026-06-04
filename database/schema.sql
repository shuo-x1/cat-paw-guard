-- 美团猫粮站点平台数据库架构
-- 创建时间: 2024年
-- 版本: 1.0

-- 创建用户数据库
CREATE DATABASE IF NOT EXISTS `meituan_cat_food` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `meituan_cat_food`;

-- 用户表
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `real_name` varchar(100) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','SUSPENDED') DEFAULT 'ACTIVE',
  `points` int DEFAULT 0,
  `coupon_count` int DEFAULT 0,
  `total_purchases` int DEFAULT 0,
  `total_amount` decimal(10,2) DEFAULT 0.00,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 优惠券表
CREATE TABLE `coupons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coupon_code` varchar(100) NOT NULL,
  `title` varchar(200) DEFAULT NULL,
  `description` text,
  `type` enum('AMOUNT','PERCENT','FREE_SHIP') NOT NULL,
  `amount` decimal(10,2) DEFAULT NULL,
  `discount` decimal(4,3) DEFAULT NULL,
  `min_amount` decimal(10,2) DEFAULT NULL,
  `status` enum('ACTIVE','USED','EXPIRED','DISABLED') DEFAULT 'ACTIVE',
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `used_at` datetime DEFAULT NULL,
  `used_for` varchar(200) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coupon_code` (`coupon_code`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_coupon_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 购买订单表
CREATE TABLE `purchase_orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(100) NOT NULL,
  `user_id` bigint NOT NULL,
  `product_id` varchar(100) DEFAULT NULL,
  `product_name` varchar(200) DEFAULT NULL,
  `product_type` varchar(50) DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  `unit_price` decimal(10,2) DEFAULT NULL,
  `total_amount` decimal(10,2) DEFAULT NULL,
  `discount_amount` decimal(10,2) DEFAULT NULL,
  `final_amount` decimal(10,2) DEFAULT NULL,
  `status` enum('PENDING','PAID','COMPLETED','CANCELLED','REFUNDED') DEFAULT 'PENDING',
  `payment_method` enum('WECHAT','ALIPAY','CREDIT_CARD') DEFAULT NULL,
  `payment_no` varchar(200) DEFAULT NULL,
  `paid_at` datetime DEFAULT NULL,
  `station_id` varchar(100) DEFAULT NULL,
  `station_name` varchar(200) DEFAULT NULL,
  `station_address` varchar(500) DEFAULT NULL,
  `qr_code` varchar(200) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_station_id` (`station_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建医护数据库
CREATE DATABASE IF NOT EXISTS `meituan_cat_food_hospital` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `meituan_cat_food_hospital`;

-- 医护人员表
CREATE TABLE `hospital_staff` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `staff_id` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `role` enum('ADMIN','DOCTOR','NURSE','KEEPER') DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','SUSPENDED') DEFAULT 'ACTIVE',
  `department` varchar(100) DEFAULT NULL,
  `position` varchar(100) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_id` (`staff_id`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 猫粮产品表
CREATE TABLE `cat_food_products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_code` varchar(100) NOT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `type` enum('DRY_FOOD','WET_FOOD','TREATS','SUPPLEMENTS') DEFAULT NULL,
  `age_group` enum('KITTEN','ADULT','SENIOR','ALL_AGES') DEFAULT NULL,
  `health_condition` enum('GENERAL','WEIGHT_CONTROL','HAIRBALL_CONTROL','DENTAL_CARE','URINARY_HEALTH') DEFAULT NULL,
  `price` decimal(10,2) DEFAULT NULL,
  `stock_quantity` int DEFAULT NULL,
  `min_stock_level` int DEFAULT NULL,
  `brand` varchar(100) DEFAULT NULL,
  `manufacturer` varchar(200) DEFAULT NULL,
  `ingredients` text,
  `nutrition_info` text,
  `status` enum('ACTIVE','DISCONTINUED','OUT_OF_STOCK') DEFAULT 'ACTIVE',
  `image_url` varchar(500) DEFAULT NULL,
  `qr_code` varchar(200) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `station_id` varchar(100) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_code` (`product_code`),
  KEY `idx_station_id` (`station_id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 猫咪绝育记录表
CREATE TABLE `cat_sterilization_records` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `record_no` varchar(100) NOT NULL,
  `cat_name` varchar(100) DEFAULT NULL,
  `cat_id` varchar(100) DEFAULT NULL,
  `gender` enum('MALE','FEMALE') DEFAULT NULL,
  `weight` decimal(5,2) DEFAULT NULL,
  `age` int DEFAULT NULL,
  `breed` varchar(100) DEFAULT NULL,
  `color` varchar(50) DEFAULT NULL,
  `owner_id` varchar(100) DEFAULT NULL,
  `owner_name` varchar(100) DEFAULT NULL,
  `owner_phone` varchar(20) DEFAULT NULL,
  `sterilization_type` enum('SPAY','NEUTER') DEFAULT NULL,
  `surgeon_id` bigint DEFAULT NULL,
  `surgeon_name` varchar(100) DEFAULT NULL,
  `surgery_date` datetime DEFAULT NULL,
  `surgery_notes` text,
  `recovery_status` enum('PRE_SURGERY','IN_SURGERY','POST_SURGERY','RECOVERING','RECOVERED') DEFAULT 'PRE_SURGERY',
  `follow_up_date` date DEFAULT NULL,
  `follow_up_notes` text,
  `status` enum('ACTIVE','ARCHIVED','DELETED') DEFAULT 'ACTIVE',
  `station_id` varchar(100) DEFAULT NULL,
  `created_by` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_record_no` (`record_no`),
  KEY `idx_cat_id` (`cat_id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_surgeon_id` (`surgeon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建管理数据库
CREATE DATABASE IF NOT EXISTS `meituan_cat_food_admin` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `meituan_cat_food_admin`;

-- 系统管理员表
CREATE TABLE `system_admins` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `admin_id` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `role` enum('SUPER_ADMIN','SYSTEM_ADMIN','DATA_ADMIN','AUDIT_ADMIN') DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','SUSPENDED','DELETED') DEFAULT 'ACTIVE',
  `department` varchar(100) DEFAULT NULL,
  `position` varchar(100) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `last_login_time` datetime DEFAULT NULL,
  `last_login_ip` varchar(50) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_id` (`admin_id`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 系统权限表
CREATE TABLE `system_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(100) NOT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `type` enum('MENU','BUTTON','API','DATA') DEFAULT NULL,
  `module` varchar(100) DEFAULT NULL,
  `resource` varchar(200) DEFAULT NULL,
  `action` varchar(100) DEFAULT NULL,
  `status` enum('ACTIVE','DISABLED') DEFAULT 'ACTIVE',
  `parent_id` bigint DEFAULT NULL,
  `sort_order` int DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色权限关联表
CREATE TABLE `role_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role` enum('SUPER_ADMIN','SYSTEM_ADMIN','DATA_ADMIN','AUDIT_ADMIN') NOT NULL,
  `permission_id` bigint NOT NULL,
  `service_scope` varchar(200) DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `assigned_by` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_role` (`role`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 系统统计表
CREATE TABLE `system_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `stat_date` date NOT NULL,
  `stat_type` enum('DAILY','WEEKLY','MONTHLY','YEARLY') DEFAULT NULL,
  `station_id` varchar(100) NOT NULL,
  `station_name` varchar(200) DEFAULT NULL,
  `total_users` int DEFAULT 0,
  `new_users` int DEFAULT 0,
  `active_users` int DEFAULT 0,
  `total_orders` int DEFAULT 0,
  `new_orders` int DEFAULT 0,
  `total_revenue` decimal(15,2) DEFAULT 0.00,
  `daily_revenue` decimal(15,2) DEFAULT 0.00,
  `total_products` int DEFAULT 0,
  `low_stock_products` int DEFAULT 0,
  `sold_products` int DEFAULT 0,
  `total_staff` int DEFAULT 0,
  `active_staff` int DEFAULT 0,
  `sterilization_records` int DEFAULT 0,
  `total_coupons` int DEFAULT 0,
  `used_coupons` int DEFAULT 0,
  `additional_data` json DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_station_type` (`stat_date`,`station_id`,`stat_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 索引优化
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_created_at ON users(created_at);
CREATE INDEX idx_coupons_user_id_status ON coupons(user_id, status);
CREATE INDEX idx_coupons_end_time ON coupons(end_time);
CREATE INDEX idx_orders_user_id_status ON purchase_orders(user_id, status);
CREATE INDEX idx_orders_created_at ON purchase_orders(created_at);
CREATE INDEX idx_orders_station_id ON purchase_orders(station_id);
CREATE INDEX idx_products_station_status ON cat_food_products(station_id, status);
CREATE INDEX idx_products_stock ON cat_food_products(stock_quantity, min_stock_level);
CREATE INDEX idx_records_station_status ON cat_sterilization_records(station_id, status);
CREATE INDEX idx_records_follow_up_date ON cat_sterilization_records(follow_up_date);
CREATE INDEX idx_admins_role_status ON system_admins(role, status);
CREATE INDEX idx_permissions_type_module ON system_permissions(type, module);
CREATE INDEX idx_statistics_date_type ON system_statistics(stat_date, stat_type);

-- 初始数据
-- 创建默认管理员账户
INSERT INTO `meituan_cat_food_admin`.`system_admins` 
(`admin_id`, `name`, `email`, `password`, `role`, `department`, `position`) VALUES 
('admin001', '超级管理员', 'admin@meituan.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'SUPER_ADMIN', '系统管理部', '系统管理员');

-- 插入基础权限
INSERT INTO `meituan_cat_food_admin`.`system_permissions` (`code`, `name`, `description`, `type`, `module`, `resource`, `action`) VALUES
('user:view', '查看用户', '查看用户信息', 'MENU', '用户管理', 'users', 'view'),
('user:create', '创建用户', '创建新用户', 'BUTTON', '用户管理', 'users', 'create'),
('user:update', '更新用户', '更新用户信息', 'BUTTON', '用户管理', 'users', 'update'),
('user:delete', '删除用户', '删除用户', 'BUTTON', '用户管理', 'users', 'delete'),

('product:view', '查看产品', '查看产品信息', 'MENU', '产品管理', 'products', 'view'),
('product:create', '创建产品', '创建新产品', 'BUTTON', '产品管理', 'products', 'create'),
('product:update', '更新产品', '更新产品信息', 'BUTTON', '产品管理', 'products', 'update'),
('product:delete', '删除产品', '删除产品', 'BUTTON', '产品管理', 'products', 'delete'),

('order:view', '查看订单', '查看订单信息', 'MENU', '订单管理', 'orders', 'view'),
('order:complete', '完成订单', '完成订单', 'BUTTON', '订单管理', 'orders', 'complete'),

('staff:view', '查看医护', '查看医护信息', 'MENU', '医护管理', 'staff', 'view'),
('staff:create', '创建医护', '创建新医护', 'BUTTON', '医护管理', 'staff', 'create'),

('statistics:view', '查看统计', '查看统计数据', 'MENU', '数据统计', 'statistics', 'view'),
('statistics:export', '导出统计', '导出统计数据', 'BUTTON', '数据统计', 'statistics', 'export');

-- 为超级管理员分配所有权限
INSERT INTO `meituan_cat_food_admin`.`role_permissions` (`role`, `permission_id`, `assigned_at`) 
SELECT 'SUPER_ADMIN', id, CURRENT_TIMESTAMP FROM `meituan_cat_food_admin`.`system_permissions`;

-- 创建存储过程和触发器

-- 自动更新低库存状态触发器
DELIMITER //
CREATE TRIGGER update_product_status_on_stock_change
    AFTER UPDATE ON cat_food_products
    FOR EACH ROW
BEGIN
    IF NEW.stock_quantity <= NEW.min_stock_level AND OLD.stock_quantity > NEW.min_stock_level THEN
        UPDATE cat_food_products SET status = 'LOW_STOCK' WHERE id = NEW.id;
    END IF;
END //
DELIMITER ;

-- 统计每日数据的存储过程
DELIMITER //
CREATE PROCEDURE UpdateDailyStatistics(IN stationId VARCHAR(100))
BEGIN
    DECLARE totalUsers INT;
    DECLARE newUsersToday INT;
    DECLARE todayOrders INT;
    DECLARE todayRevenue DECIMAL(15,2);
    
    -- 计算数据
    SELECT COUNT(*) INTO totalUsers FROM meituan_cat_food.users;
    
    SELECT COUNT(*) INTO newUsersToday FROM meituan_cat_food.users 
    WHERE DATE(created_at) = CURDATE();
    
    SELECT COUNT(*), COALESCE(SUM(final_amount), 0) INTO todayOrders, todayRevenue
    FROM meituan_cat_food.purchase_orders 
    WHERE DATE(created_at) = CURDATE() AND station_id = stationId;
    
    -- 插入或更新统计数据
    INSERT INTO system_statistics 
    (stat_date, stat_type, station_id, total_users, new_users, new_orders, daily_revenue)
    VALUES 
    (CURDATE(), 'DAILY', stationId, totalUsers, newUsersToday, todayOrders, todayRevenue)
    ON DUPLICATE KEY UPDATE 
    total_users = totalUsers,
    new_users = newUsersToday,
    new_orders = todayOrders,
    daily_revenue = todayRevenue;
END //
DELIMITER ;