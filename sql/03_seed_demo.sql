-- =====================================================================
-- 助农销售平台 · 演示数据
-- 依赖：先执行 rongxiaotong.sql、02_ext_tables.sql
-- 说明：所有账号密码均为 123456（MD5：e10adc3949ba59abbe56e057f20f883e）
-- =====================================================================

USE `rongxiaotong`;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 账号（密码统一 123456）
-- ---------------------------------------------------------------------
DELETE FROM `tb_user` WHERE `user_name` IN ('admin','laoli','wangya','zhangsan','expert01');
INSERT INTO `tb_user`
(`user_name`, `password`, `nick_name`, `phone`, `identity_num`, `address`, `role`,
 `create_time`, `update_time`, `integral`, `credit`, `avatar`, `real_name`, `farmer_level`)
VALUES
('admin',   'e10adc3949ba59abbe56e057f20f883e', '平台管理员', '18000000000', NULL, '四川省宜宾市翠屏区', 'admin',
 NOW(), NOW(), 500, 5, NULL, '管理员', NULL),
('laoli',   'e10adc3949ba59abbe56e057f20f883e', '老李的竹山', '13800000001', NULL, '四川省宜宾市兴文县', 'user',
 NOW(), NOW(), 500, 5, NULL, '李国强', 'A'),
('wangya',  'e10adc3949ba59abbe56e057f20f883e', '筠连高山茶园', '13800000002', NULL, '四川省宜宾市筠连县', 'user',
 NOW(), NOW(), 500, 5, NULL, '王娅', 'B'),
('zhangsan','e10adc3949ba59abbe56e057f20f883e', '张三', '13800000003', NULL, '四川省成都市武侯区', 'user',
 NOW(), NOW(), 500, 4, NULL, '张三', NULL),
('expert01','e10adc3949ba59abbe56e057f20f883e', '李技术', '13800000004', NULL, '四川省宜宾市翠屏区', 'expert',
 NOW(), NOW(), 500, 5, NULL, '李技术', NULL);

-- 专家档案
DELETE FROM `tb_expert` WHERE `user_name` = 'expert01';
INSERT INTO `tb_expert` (`user_name`,`real_name`,`phone`,`profession`,`position`,`belong`)
VALUES ('expert01','李技术','13800000004','茶叶与竹类种植','高级农艺师','宜宾市农业科学研究院');

-- ---------------------------------------------------------------------
-- 2. 农户资质档案（含主页门面）
-- ---------------------------------------------------------------------
DELETE FROM `tb_farmer_profile` WHERE `farmer_name` IN ('laoli','wangya');
INSERT INTO `tb_farmer_profile`
(`farmer_name`,`real_name`,`phone`,`origin`,`land_area`,`crop_category`,`years`,
 `annual_output`,`assets`,`insurance`,`debt`,`level`,`level_score`,`level_reason`,
 `cover_img`,`bio`,`cert_status`)
VALUES
('laoli','李国强','13800000001','兴文县仙峰山片区',20.00,'春笋',12,
 158000.00,'竹林 20 亩、冷库 1 座、烘干设备 1 套',1,20000.00,'A',92,
 '面积 20 亩 +30；经营 12 年 +20；有保单 +20；年产值 15.8 万 +12；负债率低 +10',
 '/upload/banner/bamboo-cover.jpg','三十年祖山竹林的守林人，一年只采一季头茬。',2),
('wangya','王娅','13800000002','筠连县巡司镇',35.00,'明前茶',8,
 240000.00,'茶园 35 亩、加工车间 1 间',0,80000.00,'B',78,
 '面积 35 亩 +38；经营 8 年 +15；无保单 -0；年产值 24 万 +15；负债偏高 +10',
 '/upload/banner/tea-cover.jpg','海拔 900 米的云雾茶园，只做清明前那一批。',2);

-- ---------------------------------------------------------------------
-- 3. 银行与贷款产品
-- ---------------------------------------------------------------------
-- 清空原有银行数据，只保留本演示用的 3 家，避免推荐结果混入无关银行
DELETE FROM `tb_bank`;
INSERT INTO `tb_bank` (`bank_id`,`bank_name`,`introduce`,`bank_phone`,`money`,`rate`,`repayment`)
VALUES
(1,'宜宾农商银行','面向种养殖户的助农小额信用贷，凭经营资质等级授信，最快 T+1 放款。','0831-8888001',100000.00,4.35,12),
(2,'中国农业银行宜宾分行','惠农 e 贷，支持春耕备耕与季节性收购，可循环使用。','0831-8888002',300000.00,4.10,24),
(3,'邮储银行宜宾市分行','极速贷，线上申请，按日计息，随借随还。','0831-8888003',50000.00,4.80,6);

-- 银行账号（银行端登录）
DELETE FROM `tb_bank_user`;
INSERT INTO `tb_bank_user`
(`user_name`,`bank_id`,`password`,`real_name`,`phone`,`role`,`create_time`,`update_time`)
VALUES
('bank_yb',1,'e10adc3949ba59abbe56e057f20f883e','农商行客户经理','0831-8888001','manager',NOW(),NOW()),
('bank_ny',2,'e10adc3949ba59abbe56e057f20f883e','农行客户经理','0831-8888002','manager',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 4. 商品（销售单）——固定 id 便于被档期、溯源、作品引用
-- ---------------------------------------------------------------------
DELETE FROM `tb_order` WHERE `order_id` IN (9001,9002,9003,9004);
INSERT INTO `tb_order`
(`order_id`,`title`,`price`,`content`,`order_status`,`type`,`picture`,`own_name`,
 `cooperation_name`,`create_time`,`update_time`,`address`)
VALUES
(9001,'兴文仙峰山头茬春笋 5 斤装',39.90,
 '现挖现发，只取破土 5cm 以内的嫩笋，去老根，冷链发出。','0','1',
 '/upload/product/sprout.jpg','laoli',NULL,'2026-11-10 09:00:00','2026-11-10 09:00:00','四川省宜宾市兴文县仙峰山片区'),
(9002,'筠连高山明前茶 半斤装',268.00,
 '清明前十来天手工采摘，一芽一叶，当日杀青揉捻。','0','1',
 '/upload/product/tea.jpg','wangya',NULL,'2026-11-05 09:00:00','2026-11-05 09:00:00','四川省宜宾市筠连县巡司镇'),
(9003,'翠屏软桃 8 个装',68.00,
 '树上熟软桃，熟到手上就能吃，顺丰冷链只发本省。','0','1',
 '/upload/product/peach.jpg','laoli',NULL,'2026-11-12 09:00:00','2026-11-12 09:00:00','四川省宜宾市翠屏区'),
(9004,'高县脐橙 10 斤装',45.00,
 '罗脐品种，果径 70-75mm，甜度 13 以上。','0','1',
 '/upload/product/orange.jpg','wangya',NULL,'2026-09-20 09:00:00','2026-09-20 09:00:00','四川省宜宾市高县');

-- ---------------------------------------------------------------------
-- 5. 时令档期（覆盖四种状态，便于演示）
-- ---------------------------------------------------------------------
DELETE FROM `tb_season_slot` WHERE `slot_no` LIKE 'SLOT-DEMO-%';
INSERT INTO `tb_season_slot`
(`slot_no`,`product_name`,`category`,`origin`,`order_id`,`slot_open`,`slot_close`,`ship_start`,
 `quota`,`sold`,`deposit_rate`,`price_ref`,`unit`,`farmer_name`,`remark`,`status`)
VALUES
('SLOT-DEMO-TEA-01','明前茶','茶叶','筠连县巡司镇',9002,'2026-11-01 00:00:00','2027-03-25 00:00:00','2027-04-02 00:00:00',
 300,137,0.30,268.00,'半斤装','wangya','清明前十来天采摘，头年冬天放票，订完即止。',2),
('SLOT-DEMO-GREEN-01','豌豆尖','蔬菜','南溪区裴石镇',NULL,'2026-11-10 00:00:00','2026-12-05 00:00:00','2026-12-12 00:00:00',
 200,23,0.10,19.90,'3 斤装','laoli','周期短，现在订，两周后地里现掐。',2),
('SLOT-DEMO-SPROUT-01','春笋','蔬菜','兴文县仙峰山片区',9001,'2027-01-15 00:00:00','2027-03-05 00:00:00','2027-03-25 00:00:00',
 500,0,0.20,39.90,'5 斤装','laoli','春节前后的头茬笋，一季只卖一次。',2),
('SLOT-DEMO-PEACH-01','水蜜桃','水果','翠屏区李庄镇',9003,'2027-05-01 00:00:00','2027-07-05 00:00:00','2027-07-25 00:00:00',
 800,0,0.20,68.00,'8 个装','laoli','软桃，熟到手上就能吃。',2),
('SLOT-DEMO-ORANGE-01','脐橙','水果','高县沙河镇',9004,'2026-09-15 00:00:00','2026-11-10 00:00:00','2026-11-25 00:00:00',
 1000,960,0.15,45.00,'10 斤装','wangya','本季预定已截止，剩余份额转候补。',4);

-- 一笔预定单（张三订 2 份明前茶）
DELETE FROM `tb_presale_order` WHERE `presale_no` = 'PS-DEMO-0001';
INSERT INTO `tb_presale_order`
(`presale_no`,`slot_id`,`user_name`,`count`,`unit_price`,`total_amount`,`deposit_amount`,
 `balance_amount`,`pay_status`,`ship_status`,`address`,`create_time`)
SELECT 'PS-DEMO-0001', `slot_id`, 'zhangsan', 2, 268.00, 536.00, 160.80, 375.20, 1, 0,
       '四川省成都市武侯区天府大道 1 号', NOW()
  FROM `tb_season_slot` WHERE `slot_no` = 'SLOT-DEMO-TEA-01';

-- ---------------------------------------------------------------------
-- 6. 溯源：一个完整批次 + 8 个节点
-- ---------------------------------------------------------------------
DELETE FROM `tb_trace_node` WHERE `batch_id` IN (SELECT `batch_id` FROM `tb_trace_batch` WHERE `batch_no` = 'TR-2027-SP-001');
DELETE FROM `tb_trace_batch` WHERE `batch_no` = 'TR-2027-SP-001';
INSERT INTO `tb_trace_batch`
(`batch_no`,`order_id`,`farmer_name`,`product_name`,`category`,`origin`,
 `lng`,`lat`,`altitude`,`avg_temp`,`rainfall`,`frost_days`,`climate_note`,`story`,
 `produce_date`,`shelf_life`,`status`,`submit_time`,`audit_time`)
VALUES
('TR-2027-SP-001',9001,'laoli','春笋','蔬菜','四川省宜宾市兴文县仙峰山片区',
 105.236800,28.207500,780,17.8,1240,296,
 '海拔 780m、昼夜温差大、土壤偏酸性，属春笋适宜区，笋体更紧实、涩味更轻。',
 '这片竹林是老李家的祖山，三十多年没打过药，一年只采这一季头茬。',
 '2027-03-28',7,2,'2027-03-29 10:12:00','2027-03-29 16:40:00');

INSERT INTO `tb_trace_node`
(`batch_id`,`node_type`,`title`,`start_date`,`end_date`,`content`,`images`,`sort_date`,`recorded_at`)
SELECT b.`batch_id`, v.`node_type`, v.`title`, v.`start_date`, v.`end_date`, v.`content`, v.`images`, v.`start_date`, v.`recorded_at`
FROM `tb_trace_batch` b
JOIN (
  SELECT 'plant' AS node_type,'竹林冬季养护' AS title,'2026-12-05' AS start_date,'2027-02-20' AS end_date,
         '入冬后培土 10cm、覆盖稻草保温，全程不施化肥不打药，为来年出笋蓄养地力。' AS content,
         '/upload/trace/sprout-01.jpg,/upload/trace/sprout-02.jpg' AS images,'2027-02-21 09:00:00' AS recorded_at
  UNION ALL SELECT 'field','春季追肥除草','2027-02-25','2027-03-20',
         '追施腐熟有机肥 200kg/亩，人工除草，不使用除草剂。','/upload/trace/sprout-03.jpg','2027-03-20 18:30:00'
  UNION ALL SELECT 'pest','病虫害防治','2027-03-10',NULL,
         '悬挂黄板诱杀成虫，物理防治为主，本季未使用化学农药。','/upload/trace/sprout-04.jpg','2027-03-10 17:00:00'
  UNION ALL SELECT 'harvest','头茬开挖','2027-03-28','2027-03-28',
         '清晨 6 点人工采挖，只取出土 5cm 以内的嫩笋，当日采挖约 300 斤。','/upload/trace/sprout-05.jpg,/upload/trace/sprout-06.jpg','2027-03-28 20:10:00'
  UNION ALL SELECT 'process','去壳分级预冷','2027-03-28','2027-03-29',
         '按粗细分三级，去老根，冷链预冷至 4℃，破损笋全部剔除。','/upload/trace/sprout-07.jpg','2027-03-29 08:00:00'
  UNION ALL SELECT 'qc','农残检测合格','2027-03-29',NULL,
         '送检农残 32 项全部未检出，报告编号 WX-2027-0329。','/upload/trace/report-qc-0329.jpg','2027-03-29 15:20:00'
  UNION ALL SELECT 'storage','入库冷藏','2027-03-29',NULL,
         '入 4℃ 冷库暂存，出库前不复温，48 小时内发出。','/upload/trace/sprout-08.jpg','2027-03-29 18:00:00'
  UNION ALL SELECT 'logistics','顺丰冷链发出','2027-03-30',NULL,
         '顺丰冷链 SF1234567890，成都方向，预计次日达。','/upload/trace/sprout-09.jpg','2027-03-30 09:30:00'
) v
WHERE b.`batch_no` = 'TR-2027-SP-001';

-- 一个待审核批次（演示后台审核）
DELETE FROM `tb_trace_batch` WHERE `batch_no` = 'TR-2027-TEA-001';
INSERT INTO `tb_trace_batch`
(`batch_no`,`order_id`,`farmer_name`,`product_name`,`category`,`origin`,
 `lng`,`lat`,`altitude`,`avg_temp`,`rainfall`,`frost_days`,`climate_note`,`story`,
 `produce_date`,`shelf_life`,`status`,`submit_time`)
VALUES
('TR-2027-TEA-001',9002,'wangya','明前茶','茶叶','四川省宜宾市筠连县巡司镇',
 104.532100,28.164200,920,16.4,1180,312,
 '海拔 900m 以上，云雾多、日照柔和，氨基酸含量高。',
 '高山云雾茶园，清明前十来天采摘，一年只做这一批。',
 '2027-04-01',540,1,'2027-03-31 09:05:00');

INSERT INTO `tb_trace_node`
(`batch_id`,`node_type`,`title`,`start_date`,`end_date`,`content`,`images`,`sort_date`,`recorded_at`)
SELECT b.`batch_id`, v.`node_type`, v.`title`, v.`start_date`, v.`end_date`, v.`content`, v.`images`, v.`start_date`, v.`recorded_at`
FROM `tb_trace_batch` b
JOIN (
  SELECT 'plant' AS node_type,'茶园冬季修剪' AS title,'2026-11-15' AS start_date,'2026-12-20' AS end_date,
         '修剪定型，施菜籽饼肥，清园防冻。' AS content,'/upload/trace/tea-01.jpg' AS images,'2026-12-20 16:00:00' AS recorded_at
  UNION ALL SELECT 'harvest','明前头采','2027-03-28','2027-04-01',
         '一芽一叶手工采摘，日均 4 斤鲜叶，只采晴天上午。','/upload/trace/tea-02.jpg','2027-04-01 18:00:00'
  UNION ALL SELECT 'process','摊青杀青揉捻','2027-04-01','2027-04-02',
         '当日摊青 6 小时，电炒锅杀青，手工揉捻整形，低温烘干。','/upload/trace/tea-03.jpg','2027-04-02 20:00:00'
) v
WHERE b.`batch_no` = 'TR-2027-TEA-001';

-- ---------------------------------------------------------------------
-- 7. 农户主页：作品与挂货
-- ---------------------------------------------------------------------
DELETE FROM `tb_feed_product` WHERE `post_id` IN (SELECT `post_id` FROM `tb_feed_post` WHERE `farmer_name` IN ('laoli','wangya'));
DELETE FROM `tb_feed_post` WHERE `farmer_name` IN ('laoli','wangya');
INSERT INTO `tb_feed_post`
(`post_id`,`farmer_name`,`title`,`content`,`media_type`,`cover`,`video_url`,`images`,
 `view_count`,`like_count`,`status`)
VALUES
(9101,'laoli','今天开挖头茬笋','天没亮就上山，这一批只出了三百来斤，破土 5 公分的才要。',2,
 '/upload/feed/sprout-cover.jpg','/upload/feed/sprout-2027.mp4',NULL,1286,143,1),
(9102,'laoli','竹林冬天的样子','入冬培土、铺稻草，整个冬天不打药，就为了春天这口嫩。',1,
 '/upload/feed/winter-cover.jpg',NULL,'/upload/feed/winter-01.jpg,/upload/feed/winter-02.jpg',864,97,1),
(9103,'wangya','海拔 900 米的云雾茶园','早上五点上山，八点前采完，露水没干的时候茶最香。',1,
 '/upload/feed/tea-cover.jpg',NULL,'/upload/feed/tea-01.jpg,/upload/feed/tea-02.jpg,/upload/feed/tea-03.jpg',2310,268,1);

INSERT INTO `tb_feed_product` (`post_id`,`order_id`,`sort_no`) VALUES
(9101,9001,1),
(9102,9001,1),
(9103,9002,1);

-- ---------------------------------------------------------------------
-- 8. 知识百科（专家文章）
-- ---------------------------------------------------------------------
DELETE FROM `tb_knowledge` WHERE `title` IN ('春笋怎么挑才不涩','明前茶和雨前茶差在哪');
INSERT INTO `tb_knowledge` (`title`,`content`,`pic_path`,`content_type`,`own_name`,`create_time`,`update_time`)
VALUES
('春笋怎么挑才不涩','看笋壳：紧实发亮的新鲜；看笋尖：偏黄不发绿的水分足；看根部：切口白净不发黑。买回家先焯水两分钟再炒，涩味基本就没了。',
 '/upload/knowledge/sprout-tip.jpg',1,'expert01',NOW(),NOW()),
('明前茶和雨前茶差在哪','明前茶采于清明前，芽叶细嫩、氨基酸高、苦涩物质少，产量低所以贵；雨前茶采于谷雨前，叶片稍厚、滋味更浓、耐泡，性价比高。日常喝雨前，送礼选明前。',
 '/upload/knowledge/tea-tip.jpg',1,'expert01',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 9. 食材营养库（12 种，数据取自中国食物成分表）
-- ---------------------------------------------------------------------
DELETE FROM `tb_food_nutrition` WHERE `food_name` IN
 ('春笋','茶叶','水蜜桃','脐橙','豌豆尖','菠菜','番茄','鸡蛋','豆腐','大米','猪肉','苹果');
INSERT INTO `tb_food_nutrition`
(`food_name`,`alias`,`energy`,`protein`,`fat`,`carb`,`fiber`,`vc`,`calcium`,`iron`,`source`)
VALUES
('春笋','竹笋,笋,春笋,冬笋,毛笋',23,2.40,0.10,3.60,2.80,5.00,9.00,0.50,'中国食物成分表第6版'),
('茶叶','绿茶,红茶,明前茶,雨前茶,毛尖,白茶,雀舌',296,26.70,1.10,50.30,14.00,19.00,325.00,14.40,'中国食物成分表第6版'),
('水蜜桃','桃,蜜桃,软桃,脆桃,黄桃',48,0.90,0.10,12.20,1.30,7.00,6.00,0.80,'中国食物成分表第6版'),
('脐橙','橙子,甜橙,脐橙,血橙,伦晚',48,0.80,0.20,11.10,0.60,33.00,20.00,0.40,'中国食物成分表第6版'),
('豌豆尖','豌豆苗,豆苗,豌豆尖,尖菜',34,4.00,0.80,4.60,1.90,67.00,40.00,4.20,'中国食物成分表第6版'),
('菠菜','',24,2.60,0.30,4.50,1.70,32.00,66.00,2.90,'中国食物成分表第6版'),
('番茄','西红柿',15,0.90,0.20,3.30,1.10,19.00,10.00,0.40,'中国食物成分表第6版'),
('鸡蛋','',144,13.30,8.80,2.80,0.00,0.00,56.00,2.00,'中国食物成分表第6版'),
('豆腐','北豆腐',98,12.20,4.80,1.50,0.50,0.00,138.00,1.90,'中国食物成分表第6版'),
('大米','稻米,粳米',346,7.40,0.80,77.90,0.70,0.00,13.00,2.30,'中国食物成分表第6版'),
('猪肉','瘦猪肉',143,20.30,6.20,1.50,0.00,0.00,6.00,3.00,'中国食物成分表第6版'),
('苹果','',53,0.40,0.20,13.70,1.70,4.00,4.00,0.60,'中国食物成分表第6版');

-- ---------------------------------------------------------------------
-- 10. 收货地址、购物车（演示下单流程）
-- ---------------------------------------------------------------------
DELETE FROM `tb_address` WHERE `own_name` = 'zhangsan';
INSERT INTO `tb_address` (`own_name`,`consignee`,`phone`,`address_detail`,`is_default`)
VALUES ('zhangsan','张三','13800000003','四川省成都市武侯区天府大道 1 号',1);

DELETE FROM `tb_shoppingcart` WHERE `own_name` = 'zhangsan';
INSERT INTO `tb_shoppingcart` (`order_id`,`count`,`own_name`,`create_time`,`update_time`)
VALUES (9002,1,'zhangsan',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 11. 融资意向 + 申请（演示银行审批）
-- ---------------------------------------------------------------------
-- 清空原贷款申请，只保留演示用的 2 条
DELETE FROM `tb_finance`;
INSERT INTO `tb_finance`
(`bank_id`,`own_name`,`real_name`,`phone`,`id_num`,`status`,`remark`,`money`,`rate`,`repayment`,
 `create_time`,`update_time`,`file_info`)
VALUES
(1,'laoli','李国强','13800000001','511500199001011234',1,'春耕备耕，购买有机肥与冷链箱',
 50000.00,4.35,12,NOW(),NOW(),'/upload/finance/laoli-contract.jpg'),
(2,'wangya','王娅','13800000002','511500199202021234',0,'采茶季用工与加工设备升级',
 80000.00,4.10,24,NOW(),NOW(),'/upload/finance/wangya-contract.jpg');

DELETE FROM `tb_financing_intention` WHERE `user_name` IN ('laoli','wangya');
INSERT INTO `tb_financing_intention`
(`user_name`,`real_name`,`address`,`amount`,`application`,`item`,`repayment_period`,`area`,`phone`,
 `create_time`,`update_time`)
VALUES
('laoli','李国强','四川省宜宾市兴文县仙峰山片区',50000,'春耕备耕','春笋',12,20,'13800000001',NOW(),NOW()),
('wangya','王娅','四川省宜宾市筠连县巡司镇',80000,'设备升级','明前茶',24,35,'13800000002',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 12. 专家问答（演示专家角色）
-- ---------------------------------------------------------------------
DELETE FROM `tb_question` WHERE `questioner` = 'zhangsan';
INSERT INTO `tb_question`
(`expert_name`,`questioner`,`phone`,`plant_name`,`title`,`question`,`answer`,`status`)
VALUES
('expert01','zhangsan','13800000003','春笋','春笋买回来放两天还能吃吗',
 '收到后没来得及做，放冰箱两天会不会老。','可以，带壳冷藏能放 3 到 5 天，但鲜味会掉，建议尽快焯水后冷冻。',1),
('expert01','zhangsan','13800000003','明前茶','明前茶用多少度的水泡',
 '家里烧开的水直接冲可以吗。','80 到 85℃ 最合适，沸水会把嫩芽烫熟，茶汤发苦。',1);

-- ---------------------------------------------------------------------
-- 完成
-- ---------------------------------------------------------------------
SELECT '演示数据导入完成' AS msg,
       (SELECT COUNT(*) FROM `tb_user`) AS users,
       (SELECT COUNT(*) FROM `tb_season_slot`) AS slots,
       (SELECT COUNT(*) FROM `tb_trace_node`) AS nodes,
       (SELECT COUNT(*) FROM `tb_feed_post`) AS posts;
