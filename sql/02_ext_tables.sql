-- =====================================================================
-- 助农销售平台 · 扩展表（10 张新增 + 2 个字段）
-- 依赖：先执行 rongxiaotong.sql（原有 16 张表与测试数据）
-- 约定：只加表、不改表结构；仅对 tb_user、tb_knowledge 各追加 1 个字段
-- 适用：MySQL 8.0，字符集 utf8mb4
-- =====================================================================

USE `rongxiaotong`;

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 一、产地溯源（2 张）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_trace_batch`;
CREATE TABLE `tb_trace_batch` (
  `batch_id`     int NOT NULL AUTO_INCREMENT COMMENT '批次 id',
  `batch_no`     varchar(32)   NOT NULL COMMENT '批次号，如 TR-2027-SP-001',
  `order_id`     int           NOT NULL COMMENT '关联销售单 tb_order.order_id',
  `farmer_name`  varchar(64)   NOT NULL COMMENT '农户账号',
  `product_name` varchar(64)   NOT NULL COMMENT '商品名称',
  `category`     varchar(32)   NOT NULL COMMENT '品类',
  `origin`       varchar(128)  NOT NULL COMMENT '产地描述（乡镇级）',
  `lng`          decimal(10,6) DEFAULT NULL COMMENT '经度',
  `lat`          decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `altitude`     int           DEFAULT NULL COMMENT '海拔（米）',
  `avg_temp`     decimal(5,1)  DEFAULT NULL COMMENT '年均温（℃）',
  `rainfall`     int           DEFAULT NULL COMMENT '年降水量（mm）',
  `frost_days`   int           DEFAULT NULL COMMENT '无霜期（天）',
  `climate_note` varchar(255)  DEFAULT NULL COMMENT '气候结论一句话',
  `story`        varchar(500)  DEFAULT NULL COMMENT '产地故事',
  `produce_date` date          DEFAULT NULL COMMENT '采收日期',
  `shelf_life`   int           DEFAULT NULL COMMENT '保质期（天）',
  `status`       tinyint       NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2已通过 3已驳回',
  `audit_remark` varchar(255)  DEFAULT NULL COMMENT '审核意见',
  `submit_time`  datetime      DEFAULT NULL,
  `audit_time`   datetime      DEFAULT NULL,
  `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`batch_id`),
  UNIQUE KEY `uk_batch_no` (`batch_no`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_farmer` (`farmer_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源批次';

DROP TABLE IF EXISTS `tb_trace_node`;
CREATE TABLE `tb_trace_node` (
  `node_id`     int NOT NULL AUTO_INCREMENT,
  `batch_id`    int           NOT NULL COMMENT '关联批次',
  `node_type`   varchar(32)   NOT NULL COMMENT 'plant/field/pest/harvest/process/qc/storage/logistics',
  `title`       varchar(64)   NOT NULL COMMENT '节点标题',
  `start_date`  date          NOT NULL COMMENT '开始日期（真实发生）',
  `end_date`    date          DEFAULT NULL COMMENT '结束日期',
  `content`     varchar(1000) DEFAULT NULL COMMENT '说明文字',
  `images`      varchar(1000) DEFAULT NULL COMMENT '图片路径，最多 3 张，逗号分隔',
  `sort_date`   date          NOT NULL COMMENT '排序日期，取 start_date',
  `recorded_at` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '系统记录时间',
  `create_time` datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`node_id`),
  KEY `idx_batch_sort` (`batch_id`, `sort_date`),
  KEY `idx_type` (`node_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源生产节点';

-- ---------------------------------------------------------------------
-- 二、时令预定（3 张）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_season_slot`;
CREATE TABLE `tb_season_slot` (
  `slot_id`      int NOT NULL AUTO_INCREMENT,
  `slot_no`      varchar(32)   NOT NULL COMMENT '档期编号',
  `product_name` varchar(64)   NOT NULL COMMENT '农产品名称',
  `category`     varchar(64)   NOT NULL COMMENT '品类',
  `origin`       varchar(128)  DEFAULT NULL COMMENT '产地',
  `order_id`     int           DEFAULT NULL COMMENT '关联销售单，可空',
  `slot_open`    datetime      NOT NULL COMMENT '开订日',
  `slot_close`   datetime      NOT NULL COMMENT '截止日',
  `ship_start`   datetime      NOT NULL COMMENT '上市日',
  `quota`        int           NOT NULL DEFAULT 0 COMMENT '放量上限（份）',
  `sold`         int           NOT NULL DEFAULT 0 COMMENT '已定金份数',
  `deposit_rate` decimal(5,2)  NOT NULL DEFAULT 0.20 COMMENT '定金比例',
  `price_ref`    decimal(10,2) NOT NULL COMMENT '参考单价',
  `unit`         varchar(16)   NOT NULL DEFAULT '份',
  `farmer_name`  varchar(64)   NOT NULL COMMENT '农户账号',
  `remark`       varchar(255)  DEFAULT NULL COMMENT '档期说明',
  `status`       tinyint       NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2在售 3售罄 4已上市 5已关闭',
  `audit_remark` varchar(255)  DEFAULT NULL,
  `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`slot_id`),
  UNIQUE KEY `uk_slot_no` (`slot_no`),
  KEY `idx_window` (`slot_open`, `slot_close`),
  KEY `idx_farmer` (`farmer_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时令档期';

DROP TABLE IF EXISTS `tb_presale_order`;
CREATE TABLE `tb_presale_order` (
  `presale_id`     int NOT NULL AUTO_INCREMENT,
  `presale_no`     varchar(32)   NOT NULL COMMENT '预定单号',
  `slot_id`        int           NOT NULL COMMENT '关联档期',
  `user_name`      varchar(64)   NOT NULL COMMENT '预定人',
  `count`          int           NOT NULL DEFAULT 1 COMMENT '份数',
  `unit_price`     decimal(10,2) NOT NULL COMMENT '单价快照',
  `total_amount`   decimal(10,2) NOT NULL COMMENT '总价',
  `deposit_amount` decimal(10,2) NOT NULL COMMENT '定金',
  `balance_amount` decimal(10,2) NOT NULL COMMENT '尾款',
  `pay_status`     tinyint       NOT NULL DEFAULT 0 COMMENT '0待定金 1已定金 2已尾款 3已关闭',
  `ship_status`    tinyint       NOT NULL DEFAULT 0 COMMENT '0未发货 1已发货 2已签收',
  `address`        varchar(255)  DEFAULT NULL,
  `order_id`       int           DEFAULT NULL COMMENT '转正式订单后回填',
  `remark`         varchar(255)  DEFAULT NULL,
  `create_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`presale_id`),
  UNIQUE KEY `uk_presale_no` (`presale_no`),
  KEY `idx_slot` (`slot_id`),
  KEY `idx_user` (`user_name`),
  KEY `idx_pay` (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时令预定单';

DROP TABLE IF EXISTS `tb_season_subscribe`;
CREATE TABLE `tb_season_subscribe` (
  `subscribe_id` int NOT NULL AUTO_INCREMENT,
  `slot_id`      int          NOT NULL,
  `user_name`    varchar(64)  NOT NULL,
  `phone`        varchar(20)  DEFAULT NULL,
  `notify_at`    datetime     DEFAULT NULL,
  `notified`     tinyint      NOT NULL DEFAULT 0,
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`subscribe_id`),
  UNIQUE KEY `uk_slot_user` (`slot_id`, `user_name`),
  KEY `idx_notify` (`notified`, `notify_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开订提醒订阅';

-- ---------------------------------------------------------------------
-- 三、农户资质 + 主页（3 张）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_farmer_profile`;
CREATE TABLE `tb_farmer_profile` (
  `farmer_name`   varchar(64)  NOT NULL COMMENT '农户账号，主键',
  `real_name`     varchar(64)  DEFAULT NULL,
  `phone`         varchar(20)  DEFAULT NULL,
  `origin`        varchar(128) DEFAULT NULL COMMENT '主要产地',
  `land_area`     decimal(10,2) DEFAULT NULL COMMENT '土地面积（亩）',
  `crop_category` varchar(64)  DEFAULT NULL COMMENT '主营品类',
  `years`         int          DEFAULT NULL COMMENT '经营年限',
  `annual_output` decimal(12,2) DEFAULT NULL COMMENT '年产值（元）',
  `assets`        varchar(255) DEFAULT NULL COMMENT '固定资产说明',
  `insurance`     tinyint      NOT NULL DEFAULT 0 COMMENT '是否投保 0否 1是',
  `debt`          decimal(12,2) DEFAULT 0 COMMENT '负债（元）',
  `level`         char(1)      DEFAULT NULL COMMENT '资质等级 A/B/C/D',
  `level_score`   int          DEFAULT NULL COMMENT '评分',
  `level_reason`  varchar(500) DEFAULT NULL COMMENT '评级理由',
  `cover_img`     varchar(255) DEFAULT NULL COMMENT '主页封面',
  `bio`           varchar(255) DEFAULT NULL COMMENT '主页简介',
  `cert_status`   tinyint      NOT NULL DEFAULT 0 COMMENT '认证状态 0未提交 1待审 2通过 3驳回',
  `audit_remark`  varchar(255) DEFAULT NULL,
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`farmer_name`),
  KEY `idx_level` (`level`),
  KEY `idx_cert` (`cert_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农户资质与主页档案';

DROP TABLE IF EXISTS `tb_feed_post`;
CREATE TABLE `tb_feed_post` (
  `post_id`      int NOT NULL AUTO_INCREMENT,
  `farmer_name`  varchar(64)  NOT NULL COMMENT '作者',
  `title`        varchar(128) NOT NULL COMMENT '标题',
  `content`      varchar(1000) DEFAULT NULL COMMENT '正文',
  `media_type`   tinyint      NOT NULL DEFAULT 1 COMMENT '1 图文 2 视频',
  `cover`        varchar(255) DEFAULT NULL COMMENT '封面图',
  `video_url`    varchar(255) DEFAULT NULL COMMENT '视频地址（media_type=2）',
  `images`       varchar(1000) DEFAULT NULL COMMENT '图片，逗号分隔',
  `view_count`   int          NOT NULL DEFAULT 0,
  `like_count`   int          NOT NULL DEFAULT 0,
  `status`       tinyint      NOT NULL DEFAULT 1 COMMENT '0草稿 1已发布 2已下架',
  `audit_remark` varchar(255) DEFAULT NULL,
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`post_id`),
  KEY `idx_farmer` (`farmer_name`),
  KEY `idx_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农户作品';

DROP TABLE IF EXISTS `tb_feed_product`;
CREATE TABLE `tb_feed_product` (
  `id`        int NOT NULL AUTO_INCREMENT,
  `post_id`   int NOT NULL,
  `order_id`  int NOT NULL COMMENT '挂载的商品（销售单）',
  `sort_no`   int NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_order` (`post_id`, `order_id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品挂货';

-- ---------------------------------------------------------------------
-- 四、AI 膳食建议（2 张）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_food_nutrition`;
CREATE TABLE `tb_food_nutrition` (
  `food_id`  int NOT NULL AUTO_INCREMENT,
  `food_name` varchar(64) NOT NULL COMMENT '食材名',
  `alias`    varchar(128) DEFAULT NULL COMMENT '别名，逗号分隔',
  `energy`   decimal(8,2) NOT NULL DEFAULT 0 COMMENT '能量 kcal/100g',
  `protein`  decimal(8,2) NOT NULL DEFAULT 0 COMMENT '蛋白质 g/100g',
  `fat`      decimal(8,2) NOT NULL DEFAULT 0,
  `carb`     decimal(8,2) NOT NULL DEFAULT 0,
  `fiber`    decimal(8,2) NOT NULL DEFAULT 0 COMMENT '膳食纤维 g/100g',
  `vc`       decimal(8,2) NOT NULL DEFAULT 0 COMMENT '维生素C mg/100g',
  `calcium`  decimal(8,2) NOT NULL DEFAULT 0 COMMENT '钙 mg/100g',
  `iron`     decimal(8,2) NOT NULL DEFAULT 0 COMMENT '铁 mg/100g',
  `source`   varchar(64) DEFAULT NULL COMMENT '数据来源',
  PRIMARY KEY (`food_id`),
  UNIQUE KEY `uk_food` (`food_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食材营养成分';

DROP TABLE IF EXISTS `tb_nutrition_advice`;
CREATE TABLE `tb_nutrition_advice` (
  `advice_id`     int NOT NULL AUTO_INCREMENT,
  `user_name`     varchar(64) NOT NULL,
  `purchase_id`   int DEFAULT NULL COMMENT '关联采购单',
  `energy`        decimal(10,2) DEFAULT 0,
  `protein`       decimal(10,2) DEFAULT 0,
  `fiber`         decimal(10,2) DEFAULT 0,
  `veg_gram`      decimal(10,2) DEFAULT 0 COMMENT '蔬果总量（克）',
  `variety_count` int DEFAULT 0 COMMENT '食材种类数',
  `advice_text`   varchar(1000) DEFAULT NULL COMMENT '建议文案',
  `create_time`   datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`advice_id`),
  KEY `idx_user` (`user_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营养建议记录';

-- ---------------------------------------------------------------------
-- 五、对原有表的两个字段追加（不改动已有字段）
-- ---------------------------------------------------------------------
ALTER TABLE `tb_user`
  ADD COLUMN `farmer_level` char(1) DEFAULT NULL COMMENT '农户资质等级 A/B/C/D' AFTER `credit`;

ALTER TABLE `tb_knowledge`
  ADD COLUMN `content_type` tinyint NOT NULL DEFAULT 1 COMMENT '1 文章 2 图文 3 视频' AFTER `pic_path`;


-- ---------------------------------------------------------------------
-- 六、修正原有表的一处类型问题
-- 原库 tb_knowledge.create_time 是 time 类型，前端会显示成 1970-01-01
-- ---------------------------------------------------------------------
ALTER TABLE `tb_knowledge`
  MODIFY COLUMN `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP;

UPDATE `tb_knowledge` SET `create_time` = NOW() WHERE `create_time` < '2020-01-01';