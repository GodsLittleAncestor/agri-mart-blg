-- =====================================================================
-- 农产品融销一体平台 · 时令预定扩展
-- 说明：新增 3 张表，不改动 rongxiaotong 库中原有的 16 张表。
--       预定单独立建表，不写入 tb_order；尾款结清后生成正式订单并回填 order_id。
-- 适用：MySQL 8.0，字符集 utf8mb4
-- =====================================================================

USE `rongxiaotong`;

-- ---------------------------------------------------------------------
-- 1. 档期主档：一个品类在一个产季里的三个时间点与放量、定金规则
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_season_slot`;
CREATE TABLE `tb_season_slot` (
  `slot_id`       int NOT NULL AUTO_INCREMENT COMMENT '档期 id',
  `slot_no`       varchar(32)  NOT NULL COMMENT '档期编号，如 SLOT-2027-SP-01',
  `product_name`  varchar(64)  NOT NULL COMMENT '农产品名称，如 春笋',
  `category`      varchar(64)  NOT NULL COMMENT '品类，用于时令日历分组',
  `origin`        varchar(128) DEFAULT NULL COMMENT '产地',
  `slot_open`     datetime     NOT NULL COMMENT '开订日：开始接单',
  `slot_close`    datetime     NOT NULL COMMENT '截止日：停止接单',
  `ship_start`    datetime     NOT NULL COMMENT '上市日：开始发货并收尾款',
  `quota`         int          NOT NULL DEFAULT 0 COMMENT '本季放量上限（份）',
  `sold`          int          NOT NULL DEFAULT 0 COMMENT '已付定金份数，防超卖依据',
  `deposit_rate`  decimal(5,2) NOT NULL DEFAULT 0.20 COMMENT '定金比例 0.10~0.30',
  `price_ref`     decimal(10,2) NOT NULL COMMENT '参考单价（元/份）',
  `unit`          varchar(16)  NOT NULL DEFAULT '份' COMMENT '计价单位',
  `farmer_name`   varchar(64)  NOT NULL COMMENT '农户账号，关联 tb_user.user_name',
  `remark`        varchar(255) DEFAULT NULL COMMENT '档期说明，卖给用户看的一句话',
  `status`        tinyint      NOT NULL DEFAULT 0 COMMENT '0草稿 1待审核 2在售 3售罄 4已上市 5已关闭',
  `create_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`slot_id`),
  UNIQUE KEY `uk_slot_no` (`slot_no`),
  KEY `idx_slot_window` (`slot_open`, `slot_close`),
  KEY `idx_ship_start` (`ship_start`),
  KEY `idx_farmer` (`farmer_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时令档期';

-- ---------------------------------------------------------------------
-- 2. 预定单：用户付定金锁定的份额
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_presale_order`;
CREATE TABLE `tb_presale_order` (
  `presale_id`     int NOT NULL AUTO_INCREMENT,
  `presale_no`     varchar(32)   NOT NULL COMMENT '预定单号',
  `slot_id`        int           NOT NULL COMMENT '关联档期',
  `user_name`      varchar(64)   NOT NULL COMMENT '预定人，关联 tb_user.user_name',
  `count`          int           NOT NULL DEFAULT 1 COMMENT '预定份数',
  `unit_price`     decimal(10,2) NOT NULL COMMENT '下单时单价快照',
  `total_amount`   decimal(10,2) NOT NULL COMMENT '总价',
  `deposit_amount` decimal(10,2) NOT NULL COMMENT '定金',
  `balance_amount` decimal(10,2) NOT NULL COMMENT '尾款',
  `pay_status`     tinyint       NOT NULL DEFAULT 0 COMMENT '0待定金 1已定金 2已尾款 3已关闭',
  `ship_status`    tinyint       NOT NULL DEFAULT 0 COMMENT '0未发货 1已发货 2已签收',
  `address`        varchar(255)  DEFAULT NULL COMMENT '收货地址快照',
  `order_id`       int           DEFAULT NULL COMMENT '转正式订单后回填 tb_order.order_id',
  `remark`         varchar(255)  DEFAULT NULL,
  `create_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`presale_id`),
  UNIQUE KEY `uk_presale_no` (`presale_no`),
  KEY `idx_slot` (`slot_id`),
  KEY `idx_user` (`user_name`),
  KEY `idx_order` (`order_id`),
  KEY `idx_pay_status` (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时令预定单';

-- ---------------------------------------------------------------------
-- 3. 开订提醒订阅
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_season_subscribe`;
CREATE TABLE `tb_season_subscribe` (
  `subscribe_id` int NOT NULL AUTO_INCREMENT,
  `slot_id`      int          NOT NULL COMMENT '关联档期',
  `user_name`    varchar(64)  NOT NULL COMMENT '订阅人',
  `phone`        varchar(20)  DEFAULT NULL COMMENT '短信提醒手机号',
  `notify_at`    datetime     DEFAULT NULL COMMENT '计划提醒时间，默认取开订日前一天',
  `notified`     tinyint      NOT NULL DEFAULT 0 COMMENT '0未提醒 1已提醒',
  `create_time`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`subscribe_id`),
  UNIQUE KEY `uk_slot_user` (`slot_id`, `user_name`),
  KEY `idx_notify` (`notified`, `notify_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开订提醒订阅';

-- ---------------------------------------------------------------------
-- 4. 示例档期数据
--    2026-11 当下：脐橙已截止、明前茶在售、绿叶菜在售；春笋与水蜜桃尚未开订
-- ---------------------------------------------------------------------
INSERT INTO `tb_season_slot`
(`slot_no`, `product_name`, `category`, `origin`, `slot_open`, `slot_close`, `ship_start`,
 `quota`, `sold`, `deposit_rate`, `price_ref`, `unit`, `farmer_name`, `remark`, `status`)
VALUES
('SLOT-2027-SP-01', '春笋',   '蔬菜', '四川省宜宾市兴文县', '2027-01-15 00:00:00', '2027-03-05 00:00:00', '2027-03-25 00:00:00',
 500, 0, 0.20, 39.90, '5 斤装', 'laoli',
 '春节前后的头茬笋，现挖现发，一季只卖一次。', 1),
('SLOT-2027-TEA-01', '明前茶', '茶叶', '四川省宜宾市筠连县', '2026-11-20 00:00:00', '2027-03-25 00:00:00', '2027-04-02 00:00:00',
 300, 137, 0.30, 268.00, '半斤装', 'wangya',
 '清明前十来天采摘，全年只有这一批，订完即止。', 2),
('SLOT-2027-PEACH-01', '水蜜桃', '水果', '四川省宜宾市翠屏区', '2027-05-01 00:00:00', '2027-07-05 00:00:00', '2027-07-25 00:00:00',
 800, 0, 0.20, 68.00, '8 个装', 'zhangxu',
 '软桃，熟到手上就能吃，只发顺丰冷链。', 1),
('SLOT-2026-ORANGE-01', '脐橙', '水果', '四川省宜宾市高县', '2026-09-15 00:00:00', '2026-11-10 00:00:00', '2026-11-25 00:00:00',
 1000, 960, 0.15, 45.00, '10 斤装', 'gaoge',
 '本季预定已截止，剩余份额转为候补。', 4),
('SLOT-2026-GREENS-01', '豌豆尖', '蔬菜', '四川省宜宾市南溪区', '2026-11-16 00:00:00', '2026-12-05 00:00:00', '2026-12-12 00:00:00',
 200, 23, 0.10, 19.90, '3 斤装', 'lisi',
 '周期短，现在订，两周后地里现掐。', 2);

-- ---------------------------------------------------------------------
-- 5. 防超卖的原子扣减示例（业务代码里用同样的语句）
-- ---------------------------------------------------------------------
-- UPDATE tb_season_slot
--    SET sold = sold + ?
--  WHERE slot_id = ?
--    AND status = 2
--    AND slot_open <= NOW() AND NOW() < slot_close
--    AND sold + ? <= quota;
-- 受影响行数为 0 时表示份额不足或不在开订期，直接返回失败，不要再查再改。

-- ---------------------------------------------------------------------
-- 6. 常用查询
-- ---------------------------------------------------------------------
-- 6.1 时令日历：当前可预定的档期，按上市日排序
-- SELECT slot_id, product_name, category, slot_close, ship_start,
--        quota - sold AS remain, price_ref, unit, remark
--   FROM tb_season_slot
--  WHERE status = 2 AND NOW() BETWEEN slot_open AND slot_close
--  ORDER BY ship_start;

-- 6.2 我的预定：带档期信息，用于「我的预定」页
-- SELECT p.presale_no, s.product_name, p.count, p.total_amount, p.deposit_amount,
--        p.balance_amount, p.pay_status, s.ship_start
--   FROM tb_presale_order p
--   JOIN tb_season_slot s ON s.slot_id = p.slot_id
--  WHERE p.user_name = ?
--  ORDER BY s.ship_start DESC;
