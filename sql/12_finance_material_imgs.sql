-- 12. 贷款申请材料图片：tb_finance 增加 material_imgs 字段（JSON：材料类型 -> 图片URL数组）
-- 只能执行一次；重复执行会报 Duplicate column 错误，可忽略
ALTER TABLE tb_finance ADD COLUMN material_imgs TEXT NULL COMMENT '申请材料图片(JSON: {"身份证复印件":["/upload/.."],...})';
