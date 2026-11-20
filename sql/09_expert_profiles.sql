-- 专家名片表：真实入库，关联 tb_user 专家账号
CREATE TABLE IF NOT EXISTS tb_expert_profile (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_name VARCHAR(255) NOT NULL UNIQUE COMMENT '关联 tb_user 专家账号',
  title VARCHAR(64) NOT NULL COMMENT '头衔',
  fields VARCHAR(128) NOT NULL COMMENT '擅长领域，逗号分隔',
  org VARCHAR(128) COMMENT '所属机构',
  intro VARCHAR(255) COMMENT '个人简介',
  consult_count INT NOT NULL DEFAULT 0 COMMENT '累计答复次数',
  sort INT NOT NULL DEFAULT 0
) COMMENT '专家名片';

INSERT INTO tb_expert_profile (user_name, title, fields, org, intro, consult_count, sort) VALUES
('liux', '高级农艺师', '茶叶栽培,茶园管理,加工工艺', '宜宾市农业科学院茶叶研究所', '川茶产区一线三十年，筠连、高县两大茶区跑了小半辈子，从开园采摘到杀青揉捻都能聊透。', 128, 1),
('lijj', '果树学硕士', '柑橘栽培,病虫害防治,水肥管理', '宜宾市叙州区农业农村局', '专攻川南晚熟柑橘，脐橙挂果期管理、黄龙病识别防治有一套，果农都叫他“李柑子”。', 96, 2),
('wyn', '农艺师', '蔬菜种植,大棚管理,时令栽培', '宜宾市翠屏区农业技术推广站', '城里人爱吃的豌豆尖、春笋、辣椒，怎么种怎么掐怎么早上市，问她就对了。', 87, 3),
('wuhan', '植物保护专家', '病虫害识别,绿色防控,科学用药', '四川省植保站宜宾工作站', '手机拍张病叶照片发过来，常见病虫害基本一眼断，绿色防控优先，用药讲安全间隔期。', 142, 4),
('zhangxu', '土壤肥料专家', '测土配方施肥,土壤改良,有机种植', '宜宾市土壤肥料工作站', '地里缺什么补什么，测土配方省肥三成不是空话，土壤酸化改良是他的看家本事。', 75, 5),
('gaoge', '农技推广员', '食用菌,经济作物,林下种养', '兴文县农业农村局', '仙峰山的竹荪、羊肚菌怎么起垄怎么管水，山林地的边角料生钱路子，他门儿清。', 64, 6);
