-- 13. 推广内容扩充：像抖音推荐页一样丰富的内容流
-- 新增 6 位认证农户 + 24 条真实感推广内容（覆盖竹笋/茶叶/苹果/脐橙/番茄/菌菇/莲藕/稻米/草莓）
-- 可重复执行：先删后插

-- ========== 一、新增 6 位认证农户账号（密码均为 123456） ==========
DELETE FROM tb_user WHERE user_name IN ('applewang','chenning','ligpeng','limush','zhanglian','sundao');
INSERT INTO tb_user(user_name, password, nick_name, phone, role, create_time, update_time, integral, credit, farmer_level, avatar, real_name) VALUES
('applewang', 'e10adc3949ba59abbe56e057f20f883e', '洛川红富士果园', '13991274001', 'farmer', NOW() - INTERVAL 420 DAY, NOW() - INTERVAL 420 DAY, 720, 7, 'A', '/upload/avatar/applewang.jpg', '王红军'),
('chenning',  'e10adc3949ba59abbe56e057f20f883e', '信丰脐橙庄园',   '15979745002', 'farmer', NOW() - INTERVAL 390 DAY, NOW() - INTERVAL 390 DAY, 680, 6, 'B', '/upload/avatar/chenning.jpg',  '陈宁'),
('ligpeng',    'e10adc3949ba59abbe56e057f20f883e', '寿光大棚番茄基地','13869636003', 'farmer', NOW() - INTERVAL 350 DAY, NOW() - INTERVAL 350 DAY, 750, 7, 'A', '/upload/avatar/ligpeng.jpg',    '李国棚'),
('limush',     'e10adc3949ba59abbe56e057f20f883e', '易门野生菌合作社','13987147004', 'farmer', NOW() - INTERVAL 300 DAY, NOW() - INTERVAL 300 DAY, 640, 6, 'B', '/upload/avatar/limush.jpg',     '李木生'),
('zhanglian',  'e10adc3949ba59abbe56e057f20f883e', '洪湖莲藕水乡',   '15872325005', 'farmer', NOW() - INTERVAL 260 DAY, NOW() - INTERVAL 260 DAY, 560, 5, 'C', '/upload/avatar/zhanglian.jpg',  '张莲芳'),
('sundao',     'e10adc3949ba59abbe56e057f20f883e', '五常稻花香农场', '15045156006', 'farmer', NOW() - INTERVAL 500 DAY, NOW() - INTERVAL 500 DAY, 690, 6, 'B', '/upload/avatar/sundao.jpg',     '孙稻');

DELETE FROM tb_farmer_profile WHERE farmer_name IN ('applewang','chenning','ligpeng','limush','zhanglian','sundao');
INSERT INTO tb_farmer_profile(farmer_name, real_name, phone, origin, land_area, crop_category, years, annual_output, insurance, level, cert_status, bio, create_time) VALUES
('applewang', '王红军', '13991274001', '陕西洛川县旧县镇', 120.00, '苹果',   18, 960000.00, 1, 'A', 2, '海拔1100米的塬上果园，昼夜温差大，苹果糖度常年14度以上', NOW() - INTERVAL 418 DAY),
('chenning',  '陈宁',   '15979745002', '江西信丰县安西镇',  80.00, '脐橙',   12, 640000.00, 1, 'B', 2, '赣州脐橙核心产区，果园直发，不泡药水不打蜡', NOW() - INTERVAL 388 DAY),
('ligpeng',    '李国棚', '13869636003', '山东寿光市稻田镇',  35.00, '设施蔬菜', 9, 780000.00, 1, 'A', 2, '两个高温大棚种番茄，熊蜂授粉，全程可溯源', NOW() - INTERVAL 348 DAY),
('limush',     '李木生', '13987147004', '云南易门县龙泉镇',  60.00, '食用菌', 15, 520000.00, 0, 'B', 2, '半野生环境种菌菇，雨季还进山捡松茸牛肝菌', NOW() - INTERVAL 298 DAY),
('zhanglian',  '张莲芳', '15872325005', '湖北洪湖市螺山镇', 200.00, '莲藕',   10, 850000.00, 1, 'C', 2, '洪湖大湖水域，两口子挖藕十几年，只出九孔湖藕', NOW() - INTERVAL 258 DAY),
('sundao',     '孙稻',   '15045156006', '黑龙江五常市民乐乡', 300.00, '水稻',  22, 1100000.00, 1, 'B', 2, '稻花香2号原产地，鸭稻共作，新米现磨现发', NOW() - INTERVAL 498 DAY);

-- ========== 二、24 条推广内容（抖音式口语化标题 + 真实场景） ==========
DELETE FROM tb_feed_post WHERE post_id > 9103 AND farmer_name IN ('laoli','wangya','applewang','chenning','ligpeng','limush','zhanglian','sundao');
INSERT INTO tb_feed_post(farmer_name, title, content, media_type, cover, images, view_count, like_count, status, create_time) VALUES
-- 老李的竹山（竹笋）
('laoli', '笋干开始晾晒了', '今年头一批笋干上架晾晒，得晒足七个日头才算好。需要的老板直接私信，三百斤现货。', 1, '/upload/feed/bamboo3.jpg', '/upload/feed/bamboo3.jpg', 986, 112, 1, NOW() - INTERVAL 2 DAY - INTERVAL 3 HOUR),
('laoli', '山里的野柿子红了', '屋后那棵老柿子树没人管，年年自己红一树。鸟吃一半人吃一半，甜得很。', 1, '/upload/feed/persimmon.jpg', '/upload/feed/persimmon.jpg', 1532, 187, 1, NOW() - INTERVAL 5 DAY - INTERVAL 8 HOUR),
('laoli', '冬笋行情咋样？评论区聊聊', '今年冬笋个头普遍比去年大，就是出笋率低点。你们那边山场啥价？', 1, '/upload/feed/sprout.png', '/upload/feed/sprout.png', 2201, 263, 1, NOW() - INTERVAL 9 DAY - INTERVAL 5 HOUR),
-- 筠连高山茶园（茶叶）
('wangya', '采茶的手速，你们见过吗', '明前茶全靠抢时间，一个熟手一天最多采四五斤芽头。视频里这位大姐采了十一年了。', 1, '/upload/feed/tea2.jpg', '/upload/feed/tea2.jpg', 3215, 402, 1, NOW() - INTERVAL 1 DAY - INTERVAL 6 HOUR),
('wangya', '杀青全靠这双手', '机器杀青快是快，但高端茶还得手工锅炒。锅温两百多度，手上全是茧子。', 1, '/upload/feed/tea3.jpg', '/upload/feed/tea3.jpg', 2876, 351, 1, NOW() - INTERVAL 4 DAY - INTERVAL 2 HOUR),
('wangya', '明前茶预订要趁早', '海拔900米，清明节前头采，一年就三百来斤。老客户已经订走一半了。', 1, '/upload/feed/tea.png', '/upload/feed/tea.png', 4102, 478, 1, NOW() - INTERVAL 8 DAY - INTERVAL 10 HOUR),
-- 洛川红富士果园（苹果）
('applewang', '红富士糖度14.8，不服来辩', '刚测的糖度仪，随便摘一个都14以上。洛川塬上的苹果，昼夜温差就是硬道理。', 1, '/upload/feed/apple1.jpg', '/upload/feed/apple1.jpg', 5320, 646, 1, NOW() - INTERVAL 1 DAY - INTERVAL 9 HOUR),
('applewang', '今天出了三千斤货', '客商的车直接开到地头，现摘现装。今年果面特别干净，80果占七成。', 1, '/upload/feed/apple2.jpg', '/upload/feed/apple2.jpg', 2688, 301, 1, NOW() - INTERVAL 3 DAY - INTERVAL 4 HOUR),
('applewang', '果窖里的苹果能存到过年', '自家建的冷藏窖，温度恒定。年后想吃脆苹果的，随时联系，现取现发。', 1, '/upload/feed/apple1.jpg', '/upload/feed/apple1.jpg', 873, 96, 1, NOW() - INTERVAL 12 DAY - INTERVAL 7 HOUR),
-- 信丰脐橙庄园（脐橙）
('chenning', '脐橙开园第一天', '盼了一年的开园日，今早五点半上山，剪了满满一车。口感已经到巅峰，再不摘要挂过头了。', 1, '/upload/feed/orange1.jpg', '/upload/feed/orange1.jpg', 4521, 527, 1, NOW() - INTERVAL 2 DAY - INTERVAL 1 HOUR),
('chenning', '人工选果，个顶个', '机器选果只看大小，我们还得看果面。瑕疵果自己吃或者低价处理，进箱的都是好果。', 1, '/upload/feed/orange2.jpg', '/upload/feed/orange2.jpg', 1980, 215, 1, NOW() - INTERVAL 6 DAY - INTERVAL 6 HOUR),
('chenning', '果树底下养了三十只鸡', '除草靠鸡，施肥靠鸡，年底还能卖一批阉鸡。果园循环这套玩法真不亏。', 1, '/upload/feed/orange1.jpg', '/upload/feed/orange1.jpg', 761, 84, 1, NOW() - INTERVAL 15 DAY - INTERVAL 3 HOUR),
-- 寿光大棚番茄基地（番茄）
('ligpeng', '大棚番茄第七穗果坐住了', '这一茬掐尖到七穗果，单株产量能到六斤。长势是近三年最好的一茬。', 1, '/upload/feed/tomato1.jpg', '/upload/feed/tomato1.jpg', 1350, 149, 1, NOW() - INTERVAL 1 DAY - INTERVAL 2 HOUR),
('ligpeng', '这串番茄留给你', '五个一批的串收番茄，沙瓤，掰开带沙。生吃就一个字：绝。评论区扣1的都安排。', 1, '/upload/feed/tomato2.jpg', '/upload/feed/tomato2.jpg', 2789, 324, 1, NOW() - INTERVAL 4 DAY - INTERVAL 9 HOUR),
('ligpeng', '草莓棚到了一箱蜜蜂', '隔壁棚的草莓到了授粉期，拉来一箱熊蜂帮忙。凌晨四点装车发省会，寿光的夜就是这样。', 1, '/upload/feed/strawberry.jpg', '/upload/feed/strawberry.jpg', 4025, 510, 1, NOW() - INTERVAL 10 DAY - INTERVAL 8 HOUR),
-- 易门野生菌合作社（菌菇）
('limush', '进山捡菌的一天', '凌晨四点打头灯进山，松茸就长在松针底下，看菌窝的经验得熬十几年。今天捡了六朵。', 1, '/upload/feed/mushroom1.jpg', '/upload/feed/mushroom1.jpg', 3610, 455, 1, NOW() - INTERVAL 1 DAY - INTERVAL 12 HOUR),
('limush', '菌棒又出了一茬', '香菇菌棒第三茬菇，一朵朵跟小伞似的掰下来，手都摸软了。烘干炉今天也没停。', 1, '/upload/feed/mushroom2.jpg', '/upload/feed/mushroom2.jpg', 1204, 143, 1, NOW() - INTERVAL 5 DAY - INTERVAL 11 HOUR),
('limush', '松茸炖鸡汤，鲜掉眉毛', '山里的松茸配自家老母鸡，小火煨两小时，汤色金黄。做法放评论区了。', 1, '/upload/feed/mushroom1.jpg', '/upload/feed/mushroom1.jpg', 2956, 389, 1, NOW() - INTERVAL 13 DAY - INTERVAL 2 HOUR),
-- 洪湖莲藕水乡（莲藕）
('zhanglian', '天不亮就下塘挖藕', '凌晨的水面飘着雾，穿下水裤下塘，高压水枪冲开泥，藕才不会断。一天下来腰都直不起来。', 1, '/upload/feed/lotus1.jpg', '/upload/feed/lotus1.jpg', 5032, 612, 1, NOW() - INTERVAL 2 DAY - INTERVAL 5 HOUR),
('zhanglian', '九孔藕，白得像玉', '洪湖的九孔湖藕，洗出来白嫩白嫩的，炖汤粉糯，清炒脆甜。不泡药水，挖出来啥样就啥样。', 1, '/upload/feed/lotus2.jpg', '/upload/feed/lotus2.jpg', 2411, 298, 1, NOW() - INTERVAL 7 DAY - INTERVAL 7 HOUR),
('zhanglian', '湖里的鱼顺便也卖了', '挖藕顺便收了网上来的鳜鱼和鲫鱼，都是湖里自然长大的。要鱼的老板留言，明天一早带出来。', 1, '/upload/feed/lotus1.jpg', '/upload/feed/lotus1.jpg', 761, 84, 1, NOW() - INTERVAL 15 DAY - INTERVAL 9 HOUR),
-- 五常稻花香农场（稻米）
('sundao', '稻花香2号开镰了', '民乐乡的核心产区，稻花香2号。今年雨水顺，穗子沉得压弯了秆。两台收割机同时下地。', 1, '/upload/feed/rice1.jpg', '/upload/feed/rice1.jpg', 6218, 734, 1, NOW() - INTERVAL 3 DAY - INTERVAL 6 HOUR),
('sundao', '新米晒场见', '收下来的稻谷摊开晾晒，晒到含水分14个半点才能进仓。翻场全靠这把木推子。', 1, '/upload/feed/rice2.jpg', '/upload/feed/rice2.jpg', 1877, 209, 1, NOW() - INTERVAL 6 DAY - INTERVAL 13 HOUR),
('sundao', '电饭锅一开，满屋子米香', '新米下锅，没菜都能干两碗。这就是稻花香2号的香味，隔壁小孩都馋哭了的程度。', 1, '/upload/feed/rice3.jpg', '/upload/feed/rice3.jpg', 3489, 428, 1, NOW() - INTERVAL 11 DAY - INTERVAL 4 HOUR);
