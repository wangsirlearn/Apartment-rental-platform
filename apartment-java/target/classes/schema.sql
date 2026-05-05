-- Pas公寓租赁系统 数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS pas_apartment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pas_apartment;

-- 用户表
CREATE TABLE IF NOT EXISTS `t_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `password` VARCHAR(128) DEFAULT NULL COMMENT '密码(加密)',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `gender` TINYINT DEFAULT 0 COMMENT '性别:0-未知,1-男,2-女',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
  `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色:USER-普通用户,ADMIN-管理员',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除:0-否,1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 公寓表
CREATE TABLE IF NOT EXISTS `t_apartment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '公寓名称',
  `address` VARCHAR(255) NOT NULL COMMENT '公寓地址',
  `latitude` DECIMAL(10,7) DEFAULT NULL COMMENT '纬度',
  `longitude` DECIMAL(10,7) DEFAULT NULL COMMENT '经度',
  `area_id` BIGINT DEFAULT NULL COMMENT '所属区域ID',
  `building_count` INT DEFAULT 0 COMMENT '楼栋数',
  `floor_count` INT DEFAULT 0 COMMENT '楼层数',
  `build_year` YEAR DEFAULT NULL COMMENT '建成年份',
  `has_elevator` TINYINT DEFAULT 0 COMMENT '是否有电梯:0-否,1-是',
  `has_parking` TINYINT DEFAULT 0 COMMENT '是否有停车位:0-否,1-是',
  `parking_fee` DECIMAL(10,2) DEFAULT NULL COMMENT '停车费/月',
  `property_fee` DECIMAL(10,2) DEFAULT NULL COMMENT '物业费/月',
  `description` TEXT COMMENT '公寓描述',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除:0-否,1-是',
  PRIMARY KEY (`id`),
  KEY `idx_area_id` (`area_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公寓表';

-- 房间表
CREATE TABLE IF NOT EXISTS `t_room` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `apartment_id` BIGINT NOT NULL COMMENT '所属公寓ID',
  `room_number` VARCHAR(20) NOT NULL COMMENT '房间号',
  `floor` INT NOT NULL COMMENT '楼层',
  `room_type` VARCHAR(20) NOT NULL COMMENT '户型(如:2室1厅)',
  `orientation` VARCHAR(20) DEFAULT NULL COMMENT '朝向(如:南)',
  `area` DECIMAL(10,2) NOT NULL COMMENT '面积(平方米)',
  `rent` DECIMAL(10,2) NOT NULL COMMENT '月租金(元)',
  `deposit` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '押金(元)',
  `payment_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式(如:押一付三)',
  `room_status` TINYINT DEFAULT 0 COMMENT '房间状态:0-待出租,1-已出租,2-已预订',
  `description` TEXT COMMENT '房间描述',
  `detail_images` TEXT COMMENT '详细图片(逗号分隔)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT DEFAULT 0 COMMENT '是否删除:0-否,1-是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_apartment_room` (`apartment_id`, `room_number`),
  KEY `idx_apartment_id` (`apartment_id`),
  KEY `idx_rent` (`rent`),
  KEY `idx_room_status` (`room_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- 配套设施表
CREATE TABLE IF NOT EXISTS `t_facility` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '设施名称',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
  `category` VARCHAR(20) DEFAULT NULL COMMENT '分类',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配套设施表';

-- 房间配套设施关联表
CREATE TABLE IF NOT EXISTS `t_room_facility` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `room_id` BIGINT NOT NULL COMMENT '房间ID',
  `facility_id` BIGINT NOT NULL COMMENT '配套设施ID',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_facility_id` (`facility_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间配套设施关联表';

-- 预约看房表
CREATE TABLE IF NOT EXISTS `t_appointment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `room_id` BIGINT NOT NULL COMMENT '房间ID',
  `appointment_time` DATETIME NOT NULL COMMENT '预约看房时间',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status` TINYINT DEFAULT 0 COMMENT '状态:0-待确认,1-已确认,2-已完成,3-已取消',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_status` (`status`),
  KEY `idx_appointment_time` (`appointment_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约看房表';

-- 合同表
CREATE TABLE IF NOT EXISTS `t_contract` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_no` VARCHAR(50) NOT NULL COMMENT '合同编号',
  `user_id` BIGINT NOT NULL COMMENT '租客ID',
  `room_id` BIGINT NOT NULL COMMENT '房间ID',
  `start_date` DATE NOT NULL COMMENT '租期开始日期',
  `end_date` DATE NOT NULL COMMENT '租期结束日期',
  `monthly_rent` DECIMAL(10,2) NOT NULL COMMENT '月租金',
  `deposit` DECIMAL(10,2) NOT NULL COMMENT '押金',
  `payment_type` VARCHAR(20) NOT NULL COMMENT '支付方式',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '合同总金额',
  `sign_date` DATE NOT NULL COMMENT '签约日期',
  `status` TINYINT DEFAULT 0 COMMENT '状态:0-待审核,1-生效中,2-已到期,3-已解约',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_contract_no` (`contract_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';

-- 浏览记录表
CREATE TABLE IF NOT EXISTS `t_browse_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `room_id` BIGINT NOT NULL COMMENT '房间ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_user_create_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览记录表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `t_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `room_id` BIGINT NOT NULL COMMENT '房间ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_room` (`user_id`, `room_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 区域表
CREATE TABLE IF NOT EXISTS `t_area` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '区域名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
  `level` INT DEFAULT 1 COMMENT '层级',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域表';

-- 短信验证码表
CREATE TABLE IF NOT EXISTS `t_sms_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `code` VARCHAR(10) NOT NULL COMMENT '验证码',
  `type` VARCHAR(20) DEFAULT 'LOGIN' COMMENT '验证码类型',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `status` TINYINT DEFAULT 0 COMMENT '状态:0-未使用,1-已使用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_phone_code` (`phone`, `code`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信验证码表';

-- 插入初始化数据
INSERT INTO `t_facility` (`name`, `icon`, `category`, `sort_order`) VALUES
('wifi', 'wifi', 'network', 1),
('空调', 'air', 'appliance', 2),
('洗衣机', 'washer', 'appliance', 3),
('冰箱', 'fridge', 'appliance', 4),
('热水器', 'water-heater', 'appliance', 5),
('床', 'bed', 'furniture', 6),
('衣柜', 'closet', 'furniture', 7),
('书桌', 'desk', 'furniture', 8),
('沙发', 'sofa', 'furniture', 9),
('电视', 'tv', 'appliance', 10);