USE rongxiaotong;

-- 商品图
UPDATE tb_order SET picture = '/upload/product/sprout.png' WHERE order_id = 9001;
UPDATE tb_order SET picture = '/upload/product/tea.png'    WHERE order_id = 9002;
UPDATE tb_order SET picture = '/upload/product/peach.jpg'  WHERE order_id = 9003;
UPDATE tb_order SET picture = '/upload/product/orange.png' WHERE order_id = 9004;

-- 用户头像
UPDATE tb_user SET avatar = '/upload/avatar/laoli.png'    WHERE user_name = 'laoli';
UPDATE tb_user SET avatar = '/upload/avatar/wangya.jpg'   WHERE user_name = 'wangya';
UPDATE tb_user SET avatar = '/upload/avatar/zhangsan.png' WHERE user_name = 'zhangsan';
UPDATE tb_user SET avatar = '/upload/avatar/admin.png'    WHERE user_name = 'admin';
UPDATE tb_user SET avatar = '/upload/avatar/expert.png'   WHERE user_name = 'expert01';

-- 农户主页封面
UPDATE tb_farmer_profile SET cover_img = '/upload/banner/bamboo.png' WHERE farmer_name = 'laoli';
UPDATE tb_farmer_profile SET cover_img = '/upload/banner/tea.png'    WHERE farmer_name = 'wangya';

-- 作品封面
UPDATE tb_feed_post SET cover = '/upload/feed/sprout.png' WHERE post_id = 9101;
UPDATE tb_feed_post SET cover = '/upload/feed/winter.png' WHERE post_id = 9102;
UPDATE tb_feed_post SET cover = '/upload/feed/tea.png'    WHERE post_id = 9103;

-- 溯源节点图
UPDATE tb_trace_node SET images = '/upload/trace/sprout-01.png,/upload/trace/sprout-02.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'plant';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-03.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'field';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-04.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'pest';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-01.png,/upload/trace/sprout-05.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'harvest';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-02.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'process';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-04.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'qc';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-03.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'storage';
UPDATE tb_trace_node SET images = '/upload/trace/sprout-05.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-SP-001') AND node_type = 'logistics';

-- 茶批次节点
UPDATE tb_trace_node SET images = '/upload/trace/tea-01.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-TEA-001') AND node_type = 'plant';
UPDATE tb_trace_node SET images = '/upload/trace/tea-02.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-TEA-001') AND node_type = 'harvest';
UPDATE tb_trace_node SET images = '/upload/trace/tea-03.png'
 WHERE batch_id = (SELECT batch_id FROM tb_trace_batch WHERE batch_no = 'TR-2027-TEA-001') AND node_type = 'process';

-- 知识百科配图
UPDATE tb_knowledge SET pic_path = '/upload/product/sprout.png' WHERE title LIKE '春笋%';
UPDATE tb_knowledge SET pic_path = '/upload/product/tea.png'    WHERE title LIKE '明前茶%';

SELECT '图片路径已更新' AS msg;
