-- 14. 首页资讯与政策公告表 tb_news
-- 内容全部为真实发布的政策文件与官方通知；轮播配图对应 web/public/images/news/ 下已存在的图片
-- 只能执行一次；重复执行会插入重复数据

CREATE TABLE IF NOT EXISTS tb_news (
  id INT AUTO_INCREMENT PRIMARY KEY,
  type VARCHAR(20) NOT NULL COMMENT 'slide=首页轮播头条 policy=政策 notice=通知 brief=资讯快讯',
  title VARCHAR(200) NOT NULL,
  summary TEXT COMMENT '摘要',
  img VARCHAR(255) COMMENT '配图路径',
  link VARCHAR(255) COMMENT '原文链接',
  publish_date VARCHAR(20) COMMENT '发布年月',
  sort INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扶贫资讯与政策公告';

-- 首页轮播头条
INSERT INTO tb_news (type, title, summary, img, publish_date, sort) VALUES
('slide', '2025年中央一号文件发布：扎实推进乡村全面振兴',
 '《中共中央 国务院关于进一步深化农村改革 扎实推进乡村全面振兴的意见》发布，围绕粮食安全、产业帮扶、农民增收作出部署，持续巩固拓展脱贫攻坚成果...',
 '/images/news/p1_1.jpg', '2025-02', 1),
('slide', '农业农村部印发《全国智慧农业行动计划（2024—2028年）》',
 '计划提出到2028年农业生产信息化率明显提升，重点建设智慧农业公共服务能力，培育智慧农业新兴业态，推动物联网、大数据、人工智能与农业深度融合...',
 '/images/news/p2_1.jpg', '2024-10', 2),
('slide', '30部门联合部署：深入开展消费帮扶助力乡村振兴',
 '发改振兴〔2021〕640号文件明确，持续扩大脱贫地区产品和服务消费，鼓励各类主体参与消费帮扶，强化产销对接，推动脱贫地区特色产业提质增效...',
 '/images/news/p3_1.jpg', '2021-05', 3),
('slide', '农产品仓储保鲜冷链物流设施建设加快推进',
 '围绕产地冷藏保鲜设施、冷链集配中心等建设重点，提升农产品产地商品化处理能力，减少产后损失，打通农产品出村进城「最初一公里」...',
 '/images/news/p4_1.jpg', '2020-07', 4);

-- 政策与通知公告
INSERT INTO tb_news (type, title, publish_date, sort) VALUES
('policy', '2025年中央一号文件：进一步深化农村改革 扎实推进乡村全面振兴', '2025-02', 1),
('policy', '《中华人民共和国乡村振兴促进法》正式施行', '2021-06', 2),
('policy', '30部门印发《深入开展消费帮扶助力巩固拓展脱贫攻坚成果的指导意见》', '2021-05', 3),
('policy', '农业农村部等10部门：推动脱贫地区特色产业可持续发展', '2021-04', 4),
('policy', '《中共中央 国务院关于巩固拓展脱贫攻坚成果同乡村振兴有效衔接的意见》', '2020-12', 5),
('notice', '农业农村部：全国智慧农业行动计划（2024—2028年）', '2024-10', 6),
('notice', '农业农村部：加快推进农产品仓储保鲜冷链物流设施建设', '2020-07', 7),
('notice', '中办国办印发《数字乡村发展战略纲要》', '2019-05', 8);

-- 资讯快讯
INSERT INTO tb_news (type, title, publish_date, sort) VALUES
('brief', '农业农村部印发《全国智慧农业行动计划（2024—2028年）》', '2024-10', 1),
('brief', '《中华人民共和国乡村振兴促进法》施行，为乡村全面振兴提供法治保障', '2021-06', 2),
('brief', '国家发展改革委等30部门联合印发消费帮扶指导意见', '2021-05', 3),
('brief', '脱贫地区农副产品网络销售平台（"832平台"）持续推进产销对接', '2021-03', 4);
