-- =====================================================================
-- 05_finance_upgrade.sql 扶贫金融业务升级
-- 1) tb_bank 增列 + 真实银行助农产品入库（利率额度参照各行公开产品页，页面标注"仅供参考"）
-- 2) tb_finance 增列（用途/还款方式/等级快照/签约/合同号/放款时间）
-- 3) 新表 tb_finance_log（流程日志）与 tb_finance_repayment（还款计划）
-- 4) 示例贷款数据（覆盖各状态，供银行端审批演示）
-- =====================================================================
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 银行产品表升级
-- ---------------------------------------------------------------------
ALTER TABLE `tb_bank`
  ADD COLUMN `product_name` VARCHAR(64) NULL COMMENT '产品名，如 惠农e贷' AFTER `bank_name`,
  ADD COLUMN `min_level` CHAR(1) NULL DEFAULT 'C' COMMENT '最低资质等级门槛 A/B/C' AFTER `repayment`,
  ADD COLUMN `guarantee` VARCHAR(32) NULL DEFAULT '信用' COMMENT '担保方式' AFTER `min_level`,
  ADD COLUMN `target` VARCHAR(128) NULL COMMENT '面向人群' AFTER `guarantee`,
  ADD COLUMN `apply_condition` VARCHAR(500) NULL COMMENT '申请条件' AFTER `target`,
  ADD COLUMN `term_options` VARCHAR(64) NULL COMMENT '可选期限(月)，逗号分隔' AFTER `apply_condition`;

-- 清空演示数据，重新入库存量真实助农产品
DELETE FROM `tb_bank`;
INSERT INTO `tb_bank`
(`bank_id`,`bank_name`,`product_name`,`introduce`,`bank_phone`,`money`,`rate`,`repayment`,
 `min_level`,`guarantee`,`target`,`apply_condition`,`term_options`)
VALUES
(1,'中国农业银行','惠农e贷',
 '农业银行面向农户的线上信用贷款，白名单预授信、线上申请、自动审批，支持随借随还。','95599',
 300000.00,3.65,24,'B','信用','从事种植养殖的农户、家庭农场主',
 '完成农户认证，资质等级 B 级及以上；土地经营 5 亩以上或有稳定种养殖收入。','6,12,24,36'),
(2,'中国建设银行','裕农快贷',
 '建设银行服务乡村振兴的信用贷款，线上测算额度，循环使用，按日计息。','95533',
 500000.00,3.85,36,'A','信用','种养殖大户、家庭农场、农业合作社成员',
 '资质等级 A 级；有土地承包合同或农业保险保单。','12,24,36'),
(3,'中国邮政储蓄银行','极速贷·信用',
 '邮储银行线上信用贷款，全流程手机办理，最快当天放款，可用于生产经营周转。','95580',
 200000.00,4.35,24,'C','信用','广大农户与个体经营者',
 '完成农户认证即可申请，资质等级 C 级及以上。','6,12,24'),
(4,'中国工商银行','兴农通·种植贷',
 '工商银行兴农通系列，面向种植场景的专属贷款，支持春耕备耕与农机购置。','95588',
 300000.00,3.70,36,'B','信用','种植大户与农技服务组织',
 '资质等级 B 级及以上；借款用途须为种植生产经营。','6,12,24,36'),
(5,'中国银行','益农贷',
 '中国银行服务农业产业链的个人经营贷款，额度高、期限长，支持抵押增信。','95566',
 1000000.00,3.90,60,'A','信用/抵押','农业产业链经营者、龙头企业合作农户',
 '资质等级 A 级；年产值 50 万以上优先。','12,24,36,60'),
(6,'宜宾农商银行','蜀信e贷',
 '四川农信线上小额信用贷，本地农商行网点服务，手续简便、利率优惠。','0831-962666',
 200000.00,4.00,36,'C','信用','辖内农户、新型农业经营主体',
 '完成农户认证即可申请，本地常住、有经营实体优先。','6,12,24,36'),
(7,'交通银行','惠农贷',
 '交通银行面向县域农户的普惠贷款，线上申请、上门核验。','95559',
 500000.00,3.85,36,'B','信用/保证','县域农户与涉农小微企业主',
 '资质等级 B 级及以上；有担保人 or 信用记录良好。','12,24,36'),
(8,'平安银行','新微贷',
 '平安银行数字普惠产品，全线上申请，按日计息、随借随还。','95511',
 300000.00,4.50,24,'C','信用','农户与小微企业主',
 '资质等级 C 级及以上；征信记录良好。','6,12,24');

-- 银行示例账号（登录密码均为 123456，MD5 e10adc3949ba59abbe56e057f20f883e）
DELETE FROM `tb_bank_user`;
INSERT INTO `tb_bank_user`
(`user_name`,`bank_id`,`password`,`real_name`,`phone`,`role`,`create_time`,`update_time`)
VALUES
('bank_ny',1,'e10adc3949ba59abbe56e057f20f883e','农行客户经理·王惠农','95599','manager',NOW(),NOW()),
('bank_yb',6,'e10adc3949ba59abbe56e057f20f883e','农商行客户经理·刘蜀信','0831-962666','manager',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 2. 贷款申请表升级
-- ---------------------------------------------------------------------
ALTER TABLE `tb_finance`
  ADD COLUMN `purpose` VARCHAR(64) NULL COMMENT '借款用途' AFTER `repayment`,
  ADD COLUMN `repay_method` VARCHAR(32) NULL DEFAULT '等额本息' COMMENT '还款方式' AFTER `purpose`,
  ADD COLUMN `level_snapshot` CHAR(1) NULL COMMENT '申请时资质等级快照' AFTER `repay_method`,
  ADD COLUMN `sign_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未签约 1已签约' AFTER `level_snapshot`,
  ADD COLUMN `sign_time` DATETIME NULL COMMENT '签约时间' AFTER `sign_status`,
  ADD COLUMN `contract_no` VARCHAR(64) NULL COMMENT '合同编号' AFTER `sign_time`,
  ADD COLUMN `loan_time` DATETIME NULL COMMENT '放款时间' AFTER `contract_no`;

-- ---------------------------------------------------------------------
-- 3. 新表：流程日志 / 还款计划
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS `tb_finance_log`;
CREATE TABLE `tb_finance_log` (
  `log_id` INT NOT NULL AUTO_INCREMENT,
  `finance_id` INT NOT NULL,
  `action` VARCHAR(32) NOT NULL COMMENT '动作：提交/受理/审批通过/驳回/签约/放款/还款/结清/撤回',
  `operator` VARCHAR(64) NOT NULL COMMENT '操作人',
  `role` VARCHAR(16) NOT NULL COMMENT 'farmer/bank/admin',
  `remark` VARCHAR(255) NULL,
  `create_time` DATETIME NOT NULL,
  PRIMARY KEY (`log_id`),
  KEY `finance_id` (`finance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS `tb_finance_repayment`;
CREATE TABLE `tb_finance_repayment` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `finance_id` INT NOT NULL,
  `term_no` INT NOT NULL COMMENT '期数，从1开始',
  `due_date` DATE NOT NULL COMMENT '应还日',
  `principal` DECIMAL(14,2) NOT NULL COMMENT '应还本金',
  `interest` DECIMAL(14,2) NOT NULL COMMENT '应还利息',
  `total` DECIMAL(14,2) NOT NULL COMMENT '应还总额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未还 1已还',
  `pay_time` DATETIME NULL COMMENT '实还时间',
  PRIMARY KEY (`id`),
  KEY `finance_id` (`finance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 4. 示例贷款数据（覆盖状态机各环节，便于银行端演示）
--    laoli：已认证 B 级（tb_farmer_profile 有档案）
-- ---------------------------------------------------------------------
DELETE FROM `tb_finance_log`;
DELETE FROM `tb_finance_repayment`;
DELETE FROM `tb_finance` WHERE finance_id >= 2000;

-- 2001 已放款·还款中（等额本息 12 期示例，含还款计划）
INSERT INTO `tb_finance`
(`finance_id`,`bank_id`,`own_name`,`real_name`,`phone`,`id_num`,`status`,`remark`,
 `money`,`rate`,`repayment`,`purpose`,`repay_method`,`level_snapshot`,`sign_status`,
 `sign_time`,`contract_no`,`loan_time`,`create_time`,`update_time`,`file_info`)
VALUES
(2001,1,'laoli','老李','13800001111','510000198001011234',3,'春耕备耕，采购有机肥与种苗',
 50000.00,3.65,12,'春耕备耕','等额本息','B',1,
 '2026-11-10 10:30:00','RXT-20261110-2001','2026-11-10 14:00:00','2026-11-08 09:00:00','2026-11-10 14:00:00','');

-- 2002 待签约（银行已审批通过，等农户确认合同）
INSERT INTO `tb_finance`
(`finance_id`,`bank_id`,`own_name`,`real_name`,`phone`,`id_num`,`status`,`remark`,
 `money`,`rate`,`repayment`,`purpose`,`repay_method`,`level_snapshot`,`sign_status`,
 `create_time`,`update_time`,`file_info`)
VALUES
(2002,6,'laoli','老李','13800001111','510000198001011234',2,'购买小型旋耕机',
 30000.00,4.00,12,'购置农机','等额本息','B',0,
 '2026-11-15 16:00:00','2026-11-18 11:00:00','');

-- 2003 审批中（银行已受理）
INSERT INTO `tb_finance`
(`finance_id`,`bank_id`,`own_name`,`real_name`,`phone`,`id_num`,`status`,`remark`,
 `money`,`rate`,`repayment`,`purpose`,`repay_method`,`level_snapshot`,`sign_status`,
 `create_time`,`update_time`,`file_info`)
VALUES
(2003,3,'laoli','老李','13800001111','510000198001011234',1,'扩大菌菇种植棚',
 80000.00,4.35,24,'扩大种养殖','等额本息','B',0,
 '2026-11-17 09:30:00','2026-11-19 10:00:00','');

-- 2004 已提交（等待银行受理）
INSERT INTO `tb_finance`
(`finance_id`,`bank_id`,`own_name`,`real_name`,`phone`,`id_num`,`status`,`remark`,
 `money`,`rate`,`repayment`,`purpose`,`repay_method`,`level_snapshot`,`sign_status`,
 `create_time`,`update_time`,`file_info`)
VALUES
(2004,6,'laoli','老李','13800001111','510000198001011234',0,'收购季周转，收购鲜笋',
 20000.00,4.00,6,'收购农产品','按期付息到期还本','B',0,
 '2026-11-19 15:20:00','2026-11-19 15:20:00','');

-- 流程日志（对应上面四笔 + 2001 的完整链路）
INSERT INTO `tb_finance_log`(`finance_id`,`action`,`operator`,`role`,`remark`,`create_time`) VALUES
(2001,'提交申请','laoli','farmer','春耕备耕，采购有机肥与种苗','2026-11-08 09:00:00'),
(2001,'已受理','bank_ny','bank','材料齐全，进入尽调','2026-11-09 10:00:00'),
(2001,'审批通过','bank_ny','bank','等级 B 级，经营稳定，同意授信 5 万','2026-11-10 09:30:00'),
(2001,'签约确认','laoli','farmer','已确认《借款合同》与《征信授权书》','2026-11-10 10:30:00'),
(2001,'放款','bank_ny','bank','放款 50000 元，生成 12 期还款计划','2026-11-10 14:00:00'),
(2002,'提交申请','laoli','farmer','购买小型旋耕机','2026-11-15 16:00:00'),
(2002,'已受理','bank_yb','bank','受理成功','2026-11-17 09:00:00'),
(2002,'审批通过','bank_yb','bank','同意授信 3 万','2026-11-18 11:00:00'),
(2003,'提交申请','laoli','farmer','扩大菌菇种植棚','2026-11-17 09:30:00'),
(2003,'已受理','bank_ny','bank','受理成功，尽调安排中','2026-11-19 10:00:00'),
(2004,'提交申请','laoli','farmer','收购季周转，收购鲜笋','2026-11-19 15:20:00');

-- 2001 还款计划：5 万、年化 3.65%、12 期等额本息（真实公式计算，已还 2 期）
-- 月供 = P*r*(1+r)^n/((1+r)^n-1)，r=3.65%/12=0.00304167，月供 ≈ 4245.42
INSERT INTO `tb_finance_repayment`
(`finance_id`,`term_no`,`due_date`,`principal`,`interest`,`total`,`status`,`pay_time`) VALUES
(2001,1,'2026-12-10',4093.33,152.08,4245.41,0,NULL),
(2001,2,'2027-01-10',4105.79,139.62,4245.41,0,NULL),
(2001,3,'2027-02-10',4118.28,127.13,4245.41,0,NULL),
(2001,4,'2027-03-10',4130.80,114.61,4245.41,0,NULL),
(2001,5,'2027-04-10',4143.36,102.05,4245.41,0,NULL),
(2001,6,'2027-05-10',4155.95,89.46,4245.41,0,NULL),
(2001,7,'2027-06-10',4168.58,76.83,4245.41,0,NULL),
(2001,8,'2027-07-10',4181.24,64.17,4245.41,0,NULL),
(2001,9,'2027-08-10',4193.94,51.47,4245.41,0,NULL),
(2001,10,'2027-09-10',4206.67,38.74,4245.41,0,NULL),
(2001,11,'2027-10-10',4219.44,25.97,4245.41,0,NULL),
(2001,12,'2027-11-10',4232.24,13.14,4245.38,0,NULL);
UPDATE `tb_finance_repayment` SET status=1,pay_time='2026-12-10 09:00:00' WHERE finance_id=2001 AND term_no IN (1,2);

-- 说明：利率与额度参照各行公开产品页，课程演示数据，实际以银行审批为准
