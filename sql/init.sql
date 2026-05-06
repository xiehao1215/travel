-- 创建数据库
CREATE DATABASE IF NOT EXISTS tourism DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourism;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL       COMMENT '加密密码',
    `nickname`    VARCHAR(50)  DEFAULT NULL   COMMENT '昵称',
    `avatar`      VARCHAR(255) DEFAULT NULL   COMMENT '头像URL',
    `email`       VARCHAR(100) DEFAULT NULL   COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL   COMMENT '手机号',
    `role`        TINYINT      DEFAULT 0      COMMENT '角色 0-普通用户 1-管理员',
    `status`      TINYINT      DEFAULT 1      COMMENT '状态 1-正常 0-禁用',
    `deleted`     TINYINT      DEFAULT 0      COMMENT '逻辑删除',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 景点表
CREATE TABLE IF NOT EXISTS `attraction` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(100) NOT NULL       COMMENT '景点名称',
    `description` TEXT                         COMMENT '景点描述',
    `address`     VARCHAR(255) DEFAULT NULL   COMMENT '地址',
    `latitude`    DOUBLE       DEFAULT NULL   COMMENT '纬度',
    `longitude`   DOUBLE       DEFAULT NULL   COMMENT '经度',
    `floor`       INT          DEFAULT NULL   COMMENT '所在楼层(室内导航)',
    `category`    VARCHAR(50)  DEFAULT NULL   COMMENT '分类(自然/人文/美食/购物)',
    `rating`      DOUBLE       DEFAULT 0      COMMENT '评分',
    `popularity`  INT          DEFAULT 0      COMMENT '热度(用于推荐排序)',
    `image`       VARCHAR(255) DEFAULT NULL   COMMENT '封面图',
    `price`       DECIMAL(10,2) DEFAULT 0.00 COMMENT '门票价格',
    `open_time`   VARCHAR(100) DEFAULT NULL   COMMENT '开放时间',
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_category` (`category`),
    INDEX `idx_rating` (`rating`),
    INDEX `idx_popularity` (`popularity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 景点间路径表（图结构）
CREATE TABLE IF NOT EXISTS `path` (
    `id`              BIGINT  AUTO_INCREMENT PRIMARY KEY,
    `from_attraction_id` BIGINT NOT NULL COMMENT '起点景点ID',
    `to_attraction_id`   BIGINT NOT NULL COMMENT '终点景点ID',
    `distance`        DOUBLE  NOT NULL    COMMENT '距离(公里/米)',
    `duration`        INT     DEFAULT NULL COMMENT '步行时间(分钟)',
    `transport`       VARCHAR(20) DEFAULT 'walk' COMMENT '交通方式 walk/bus/car',
    `deleted`         TINYINT DEFAULT 0,
    INDEX `idx_from` (`from_attraction_id`),
    INDEX `idx_to` (`to_attraction_id`),
    UNIQUE KEY `uk_path` (`from_attraction_id`, `to_attraction_id`, `transport`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点路径表';

-- 日记表
CREATE TABLE IF NOT EXISTS `diary` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT       NOT NULL       COMMENT '作者ID',
    `title`       VARCHAR(200) NOT NULL       COMMENT '标题',
    `content`     TEXT                         COMMENT '内容',
    `cover_image` VARCHAR(255) DEFAULT NULL   COMMENT '封面图',
    `location`    VARCHAR(100) DEFAULT NULL   COMMENT '地点',
    `is_public`   TINYINT      DEFAULT 1      COMMENT '是否公开 1-公开 0-私密',
    `view_count`  INT          DEFAULT 0      COMMENT '浏览次数',
    `like_count`  INT          DEFAULT 0      COMMENT '点赞数',
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_public` (`is_public`, `create_time`),
    FULLTEXT INDEX `ft_content` (`title`, `content`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游日记表';

-- 用户收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`            BIGINT  AUTO_INCREMENT PRIMARY KEY,
    `user_id`       BIGINT  NOT NULL,
    `attraction_id` BIGINT  NOT NULL,
    `deleted`       TINYINT DEFAULT 0,
    `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_attraction` (`user_id`, `attraction_id`),
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 文件记录表
CREATE TABLE IF NOT EXISTS `file_record` (
    `id`          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT       DEFAULT NULL   COMMENT '上传用户ID',
    `original_name` VARCHAR(255) NOT NULL     COMMENT '原始文件名',
    `stored_name` VARCHAR(255) NOT NULL       COMMENT '存储文件名',
    `url`         VARCHAR(500) NOT NULL       COMMENT '访问URL',
    `size`        BIGINT       DEFAULT 0      COMMENT '文件大小(字节)',
    `mime_type`   VARCHAR(100) DEFAULT NULL   COMMENT 'MIME类型',
    `deleted`     TINYINT      DEFAULT 0,
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件记录表';

-- 插入测试数据
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '管理员', 1),
('test', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '测试用户', 0);

INSERT INTO `attraction` (`name`, `description`, `latitude`, `longitude`, `floor`, `category`, `rating`, `popularity`) VALUES
('故宫博物院', '中国明清两代的皇家宫殿，世界文化遗产', 39.9163, 116.3972, NULL, '人文', 4.8, 1000),
('长城', '世界奇迹之一，雄伟的古代防御工程', 40.4319, 116.5704, NULL, '人文', 4.7, 950),
('颐和园', '中国古典园林的巅峰之作', 39.9999, 116.2755, NULL, '人文', 4.6, 800),
('天坛公园', '明清帝王祭天祈福的场所', 39.8822, 116.4066, NULL, '人文', 4.5, 700),
('北京环球度假区', '全球第五座环球影城主题公园', 39.8436, 116.6726, NULL, '购物', 4.4, 900),
('南锣鼓巷', '北京最古老的街区之一', 39.9375, 116.4032, NULL, '美食', 4.3, 600),
('香山公园', '北京西郊著名皇家园林', 39.9918, 116.1798, NULL, '自然', 4.4, 500),
('国家博物馆', '中华文明的典藏宝库', 39.9054, 116.3976, NULL, '人文', 4.6, 650);

INSERT INTO `path` (`from_attraction_id`, `to_attraction_id`, `distance`, `duration`, `transport`) VALUES
(1, 4, 3.8, 50, 'walk'),
(1, 6, 2.5, 30, 'walk'),
(1, 8, 1.2, 15, 'walk'),
(2, 5, 60.0, 90, 'car'),
(2, 7, 45.0, 60, 'car'),
(3, 7, 10.0, 20, 'car'),
(3, 1, 12.0, 25, 'car'),
(4, 8, 1.5, 20, 'walk'),
(4, 6, 3.0, 40, 'walk'),
(5, 2, 60.0, 90, 'car'),
(6, 1, 2.5, 30, 'walk'),
(6, 4, 3.0, 40, 'walk'),
(7, 2, 45.0, 60, 'car'),
(7, 3, 10.0, 20, 'car'),
(8, 1, 1.2, 15, 'walk'),
(8, 4, 1.5, 20, 'walk');
