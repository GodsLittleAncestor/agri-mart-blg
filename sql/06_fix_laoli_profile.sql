-- =====================================================================
-- 修复：laoli 资质档案中文乱码（?? 污染）+ 清理 API 测试残留数据
-- 执行方式：mysql --default-character-set=utf8mb4 < 06_fix_laoli_profile.sql
-- =====================================================================

USE `rongxiaotong`;
SET NAMES utf8mb4;

-- 1. 修复 laoli 资质档案乱码字段（数值与等级评定结果保持不变）
UPDATE `tb_farmer_profile`
SET `real_name`     = '李国强',
    `origin`        = '兴文县仙峰山片区',
    `crop_category` = '春笋',
    `assets`        = '竹林20亩、冷库1座、烘干设备1套'
WHERE `farmer_name` = 'laoli';

-- 2. 清理 API 测试残留的贷款数据（编号 2007-2010，用途“API测试-购买农资”）
DELETE FROM `tb_finance` WHERE `purpose` LIKE 'API测试%';
-- 关联的流程日志与还款计划一并清理（孤儿数据）
DELETE FROM `tb_finance_log` WHERE `finance_id` NOT IN (SELECT `finance_id` FROM `tb_finance`);
DELETE FROM `tb_finance_repayment` WHERE `finance_id` NOT IN (SELECT `finance_id` FROM `tb_finance`);

-- 3. 清理 API 测试残留的推广内容
DELETE FROM `tb_feed_product` WHERE `post_id` IN (SELECT `post_id` FROM `tb_feed_post` WHERE `title` LIKE 'API测试%');
DELETE FROM `tb_feed_post` WHERE `title` LIKE 'API测试%';
