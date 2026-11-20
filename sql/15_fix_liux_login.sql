-- =====================================================================
-- 修复：专家演示账号 liux 无法登录（01_base.sql 遗留 bcrypt 密码，
--       现认证统一使用 MD5，重置为 123456 与其他演示账号一致）
-- 执行方式：mysql --default-character-set=utf8mb4 < 15_fix_liux_login.sql
-- =====================================================================

USE `rongxiaotong`;
SET NAMES utf8mb4;

UPDATE `tb_user`
SET `password` = 'e10adc3949ba59abbe56e057f20f883e',
    `role`     = 'expert'
WHERE `user_name` = 'liux';
