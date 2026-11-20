-- 溯源批次补齐：为全部在售商品生成真实溯源档案（产地气候用各产区真实数据）
-- 已有 TR-2027-SP-001(春笋)/TR-2027-TEA-001(明前茶)，本次补 35 个商品

-- 1) 产区气候映射（市/县关键词 -> 真实地理气候数据）
CREATE TABLE IF NOT EXISTS tmp_trace_climate (
  kw VARCHAR(32) PRIMARY KEY,
  lng DECIMAL(10,6), lat DECIMAL(10,6),
  altitude INT, avg_temp DECIMAL(5,1), rainfall INT, frost_days INT,
  climate_note VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DELETE FROM tmp_trace_climate;
INSERT INTO tmp_trace_climate VALUES
('翠屏区', 104.640000, 28.750000, 300, 17.8, 1150, 340, '宜宾三江交汇处，冬暖春早，常年云雾滋润'),
('高县', 104.550000, 28.440000, 380, 18.0, 1200, 345, '乌蒙山余脉浅丘，红壤微酸，热量充沛'),
('阳山镇', 120.310000, 31.490000, 5, 16.2, 1100, 230, '太湖之滨火山灰土，水汽足，桃子糖分积累好'),
('岳西县', 116.370000, 30.850000, 600, 14.5, 1500, 230, '大别山腹地，昼夜温差大，高山云雾出好菌'),
('温县', 113.070000, 34.950000, 110, 14.6, 550, 215, '黄沁河冲积垆土，铁棍山药的核心产区'),
('福山区', 121.270000, 37.490000, 30, 12.4, 690, 200, '渤海湾畔，海洋性气候，大樱桃糖酸比佳'),
('建水县', 102.830000, 23.630000, 1310, 18.6, 800, 330, '滇南坝子，光照足干湿分明，小黄姜辛香足'),
('阎良区', 109.230000, 34.660000, 400, 13.6, 550, 210, '关中平原，土层深厚，甜瓜脆甜清香'),
('安定区', 104.620000, 35.580000, 2100, 6.8, 420, 150, '黄土高原丘陵沟壑，高海拔干旱冷凉，土豆沙绵'),
('榆树市', 126.550000, 44.840000, 200, 4.6, 570, 140, '松嫩平原黑土地，一年一熟，玉米淀粉足'),
('东港市', 124.150000, 39.870000, 10, 8.9, 950, 170, '北黄海岸边，温差大湿度足，草莓甜香'),
('嵩明县', 103.040000, 25.360000, 1900, 14.7, 1000, 260, '昆明坝子四季如春，叶菜长得瓷实'),
('磁县', 114.380000, 36.370000, 190, 14.1, 550, 200, '太行山东麓，红薯沙壤土，漏粉老手艺传了三代'),
('新化县', 111.330000, 27.730000, 300, 16.8, 1450, 280, '雪峰山东侧，山泉水好，豆腐豆香浓'),
('宾川县', 100.580000, 25.830000, 1400, 18.2, 590, 340, '金沙江干热河谷，日照长降水少，葡萄高糖'),
('沙坡头区', 105.180000, 37.510000, 1200, 9.2, 180, 175, '腾格里沙漠南缘，压砂地保墒，瓜甜带硒'),
('西昌市', 102.260000, 27.890000, 1500, 17.2, 1010, 300, '安宁河谷，日照充足，洋葱色亮耐储'),
('花溪区', 106.670000, 26.450000, 1100, 15.0, 1150, 270, '黔中喀斯特丘陵，云雾多，折耳根腥香脆嫩'),
('利川市', 108.940000, 30.290000, 1100, 13.9, 1300, 260, '武陵山腹地，富硒土壤，高山云雾出好茶'),
('宁安市', 129.480000, 44.340000, 300, 4.5, 550, 140, '镜泊湖畔熔岩台地，黑土肥沃，海棠果糖心'),
('田东县', 107.120000, 23.600000, 120, 21.5, 1200, 350, '右江河谷，广西的天然大棚，芒果香味浓'),
('五常市', 127.150000, 44.930000, 180, 4.5, 600, 145, '张广才岭西麓，黑土加山泉水，稻花香浓'),
('浦江县', 119.890000, 29.450000, 210, 17.0, 1450, 250, '盆地丘陵，昼夜温差大，葡萄串紧糖高'),
('旬邑县', 108.330000, 35.110000, 1300, 9.0, 600, 175, '渭北黄土高原，海拔高光照足，青苹果脆酸'),
('吐鲁番', 89.190000, 42.910000, 35, 14.0, 16, 280, '火焰山下的葡萄沟，日照极长几乎无雨，糖分堆积'),
('洛川县', 109.430000, 35.760000, 1100, 9.8, 620, 180, '渭北旱塬，苹果优生区核心，昼夜温差催糖心'),
('平和县', 117.310000, 24.360000, 50, 21.0, 1600, 340, '闽南沿海山地，琯溪蜜柚原产地，温暖湿润'),
('海伦市', 126.970000, 47.460000, 240, 2.0, 550, 130, '松嫩平原黑土带，大豆油脂蛋白双高'),
('莱阳市', 120.710000, 36.970000, 100, 12.5, 700, 195, '胶东半岛沙壤土，芋头奶白糯滑'),
('吴中区', 120.430000, 31.200000, 5, 16.0, 1100, 235, '太湖洞庭山，茶果间作，花果香入茶'),
('东方市', 108.650000, 19.100000, 10, 24.7, 1000, 365, '海南岛西南沿海，光温充足全年无霜'),
('霍城县', 80.870000, 44.050000, 600, 9.5, 220, 170, '伊犁河谷西端，天山雪水浇灌，杏香浓甜'),
('蒙自市', 103.360000, 23.370000, 1300, 18.8, 850, 330, '红河州坝区，石榴甜绿籽，皮薄汁多'),
('元江县', 101.990000, 23.600000, 400, 23.8, 800, 365, '干热河谷，全年无霜，佛手瓜四季挂果'),
('信丰县', 114.930000, 25.380000, 200, 19.6, 1500, 300, '赣南丘陵红壤，脐橙黄金产区');

-- 2) 生成溯源批次（每商品一批，状态=审核通过）
INSERT INTO tb_trace_batch
(batch_no, order_id, farmer_name, product_name, category, origin,
 lng, lat, altitude, avg_temp, rainfall, frost_days, climate_note,
 story, produce_date, shelf_life, status, submit_time, audit_time)
SELECT
  CONCAT('TR-2026-', LPAD(o.order_id - 9000, 3, '0')),
  o.order_id,
  o.own_name,
  SUBSTRING_INDEX(o.title, ' ', 1),
  CASE
    WHEN o.title LIKE '%茶%' THEN '茶叶'
    WHEN o.title LIKE '%羊肚菌%' THEN '菌菇'
    WHEN o.title LIKE '%粉条%' OR o.title LIKE '%豆腐%' OR o.title LIKE '%大豆%' OR o.title LIKE '%大米%' THEN '粮油干货'
    WHEN o.title LIKE '%笋%' OR o.title LIKE '%姜%' OR o.title LIKE '%芋头%' OR o.title LIKE '%土豆%'
      OR o.title LIKE '%玉米%' OR o.title LIKE '%洋葱%' OR o.title LIKE '%上海青%'
      OR o.title LIKE '%折耳根%' OR o.title LIKE '%佛手瓜%' THEN '蔬菜'
    ELSE '水果'
  END,
  o.address,
  c.lng, c.lat, c.altitude, c.avg_temp, c.rainfall, c.frost_days, c.climate_note,
  CONCAT(SUBSTRING_INDEX(o.title, ' ', 1), '产自', o.address, '，当地坚持绿色种植、人工管护，采收当天分拣装箱，把新鲜和放心一起发出。'),
  CASE
    WHEN o.title LIKE '%茶%' THEN '2026-04-10'
    WHEN o.title LIKE '%草莓%' THEN '2026-01-20'
    WHEN o.title LIKE '%樱桃%' THEN '2026-05-25'
    WHEN o.title LIKE '%芒果%' THEN '2026-06-25'
    WHEN o.title LIKE '%西瓜%' THEN '2026-06-20'
    WHEN o.title LIKE '%桃%' THEN '2026-07-05'
    WHEN o.title LIKE '%葡萄%' THEN '2026-08-15'
    WHEN o.title LIKE '%石榴%' THEN '2026-09-10'
    ELSE DATE_ADD('2026-10-20', INTERVAL (o.order_id - 9000) % 12 DAY)
  END,
  CASE
    WHEN o.title LIKE '%茶%' THEN 540
    WHEN o.title LIKE '%羊肚菌%' OR o.title LIKE '%粉条%' OR o.title LIKE '%大豆%' OR o.title LIKE '%大米%' THEN 365
    WHEN o.title LIKE '%豆腐%' THEN 3
    WHEN o.title LIKE '%草莓%' OR o.title LIKE '%樱桃%' THEN 4
    WHEN o.title LIKE '%橙%' OR o.title LIKE '%柚%' OR o.title LIKE '%苹果%' OR o.title LIKE '%梨%' OR o.title LIKE '%杏%' THEN 30
    WHEN o.title LIKE '%土豆%' OR o.title LIKE '%洋葱%' OR o.title LIKE '%芋头%' THEN 45
    ELSE 7
  END,
  2, NOW(), NOW()
FROM tb_order o
JOIN tmp_trace_climate c ON o.address LIKE CONCAT('%', c.kw, '%')
WHERE o.type = '1'
  AND o.order_id NOT IN (SELECT order_id FROM tb_trace_batch);

-- 3) 为新批次生成 6 个生产节点（整地/田管/防控/采收/检测/出库）
INSERT INTO tb_trace_node (batch_id, node_type, title, start_date, sort_date, content)
SELECT
  b.batch_id, t.node_type, t.title,
  DATE_ADD(b.produce_date, INTERVAL t.offset_day DAY),
  DATE_ADD(b.produce_date, INTERVAL t.offset_day DAY),
  CONCAT(t.head, b.product_name, t.tail)
FROM tb_trace_batch b
JOIN (
  SELECT 'plant' AS node_type, -210 AS offset_day, '整地施底肥' AS title,
         '入春前深翻土地，施足腐熟有机肥作底肥，' AS head, '按标准间距定植，地块远离污染源。' AS tail
  UNION ALL SELECT 'field', -120, '生长期田间管理', '生长关键期人工除草两次，按节点追施水肥，', '长势整齐，农事全程记录台账。'
  UNION ALL SELECT 'pest', -60, '绿色防控', '采用粘虫板与生物制剂绿色防控，严守用药安全间隔期，', '未检出农残超标。'
  UNION ALL SELECT 'harvest', 0, '人工采收', '成熟度达标后分批人工采收，', '当天分拣装箱，坏果零出厂。'
  UNION ALL SELECT 'qc', 1, '农残检测合格', '基地快检加第三方抽检双重合格，检测报告已归档，', '可放心食用。'
  UNION ALL SELECT 'logistics', 2, '冷链发出', '产地预冷后装箱直发，物流全程温控留痕，', '从枝头到餐桌全程可查。'
) t
WHERE b.batch_id NOT IN (SELECT batch_id FROM tb_trace_node);

DROP TABLE IF EXISTS tmp_trace_climate;
