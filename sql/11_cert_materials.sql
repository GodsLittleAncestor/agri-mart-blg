-- 11. 农户认证材料图片：tb_farmer_profile 增加 materials 字段（JSON 数组存图片 URL）
-- 只能执行一次；重复执行会报 Duplicate column 错误，可忽略
ALTER TABLE tb_farmer_profile ADD COLUMN materials TEXT NULL COMMENT '认证材料图片URL列表(JSON数组)：身份证、土地承包合同、保单等';
