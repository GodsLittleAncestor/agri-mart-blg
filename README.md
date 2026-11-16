# agri-mart-BLG　农产品融销一体平台

> 宜宾学院 计算机学院 2024 级秋季实训项目
> 以数字经济为基础的农产品线上交易市场，打通农户与消费者之间的直连渠道。

---

## 一、项目简介

平台面向三类用户（普通用户 / 专家 / 管理员）与银行侧机构，提供农产品交易、时令预定、专家咨询、知识百科、在线融资五大业务能力，并用 Python 服务补充「智能融资匹配」与「农产品价格预测」两项智能能力。

| 模块 | 主要功能 |
| --- | --- |
| 用户 | 注册登录、个人资料、积分与信誉、收货地址、购物车 |
| 交易 | 销售订单 / 需求订单发布、合作、下单、采购、订单状态流转、支付 |
| 时令预定 | 农户按产季设档期（开订 / 截止 / 上市）、按节气浏览时令日历、付定金锁定份额、上市前补尾款、开订提醒 |
| 专家服务 | 在线提问、预约下乡咨询、专家答复 |
| 知识百科 | 农技文章发布、评论互动 |
| 融资 | 银行产品展示、贷款申请、银行审批、智能融资匹配（推荐算法） |
| 扩展 | 农产品价格预测（线性回归 / LSTM / 随机森林） |

> 时令预定的设计背景与规则见 [docs/助农销售平台功能扩展方案-V1.1.docx](docs/助农销售平台功能扩展方案-V1.1.docx) 第五章：农产品按季上市，平台不做「随时下单」，而是按档期放量，农户先拿到订单再组织生产（订单农业）。

## 二、技术架构

| 层 | 技术选型 |
| --- | --- |
| 主站后端 `server` | Spring Boot 3.2.3 · JDK 17 · MyBatis · PageHelper · Spring Security + JWT · MySQL 8 · Redis |
| 主站前端 `web` | Vue 3 · Vite · Element Plus · Vuex · Vue Router · Tailwind CSS |
| 银行端后端 `bank-server` | Spring Boot · MyBatis · MySQL（独立工程，独立部署） |
| 银行端前端 `bank-web` | Vue 3 · Vite · Element Plus |
| 智能服务 `python` | Python 3 · Flask · pandas · scikit-learn / PyTorch |

## 三、目录结构

```text
agri-mart-BLG/
├── server/                 # 主站后端（Spring Boot）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/qst/crop/     # 业务代码：controller / service / mapper / entity
│       └── resources/
│           ├── application.yml    # 端口 9090，数据库 rongxiaotong
│           └── mapper/            # MyBatis XML
├── web/                    # 主站前端（Vue 3）
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/            # axios 封装
│       ├── router/         # 路由
│       ├── store/          # Vuex
│       ├── views/          # 页面
│       └── assets/         # 图片 / 字体
├── bank-server/            # 银行端后端（Spring Boot）
├── bank-web/               # 银行端前端（Vue 3）
├── python/
│   ├── recommend/          # 基于内容的融资推荐算法 + Flask 服务
│   └── price/              # 农产品价格预测（LR / LSTM / RFR）+ Flask 服务
├── sql/
│   ├── rongxiaotong.sql          # 主库结构与测试数据（16 张表）
│   ├── ext_seasonal_presale.sql  # 时令预定扩展：3 张新表 + 示例档期
│   └── tb_price.sql              # 农产品历史价格数据（价格预测用）
└── docs/
    ├── templates/                # 学院提供的 8 份文档模板 + 日程表 + 答辩 PPT 模板
    ├── 助农销售平台功能扩展方案-V1.1.docx   # 溯源 / AI 建议 / 时令预定 三块扩展的设计输入
    └── (交付文档)                # 可行性研究 / 需求规格 / 概要设计 / 详细设计 /
                                  # 数据库设计 / 测试报告 / 用户手册 / 项目计划书
```

## 四、环境准备

| 软件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 17 | 编译与运行后端 |
| Maven | 3.6+ | 建议使用 IDEA 内置的 Maven |
| Node.js | 22.x | 前端构建 |
| MySQL | 8.0 | 字符集 utf8mb4 |
| Redis | 5+ | 主站后端依赖（缓存 / 登录态） |
| Python | 3.8 ~ 3.10 | 智能服务（价格预测的 LSTM 建议 3.8） |

## 五、启动步骤

### 1. 初始化数据库

```bash
mysql -uroot -p < sql/rongxiaotong.sql          # 主库（含测试数据）
mysql -uroot -p < sql/ext_seasonal_presale.sql  # 时令预定扩展（3 张表 + 示例档期）
mysql -uroot -p < sql/tb_price.sql              # 价格预测数据集（可选）
```

> `server/src/main/resources/application.yml` 中数据库账号默认为 `root / 123456`，本机不一致时请自行修改。

### 2. 启动主站后端

```bash
cd server
mvn spring-boot:run
```

默认端口 `9090`，接口文档 <http://localhost:9090/swagger-ui/index.html>。

### 3. 启动主站前端

```bash
cd web
npm install
npm run dev
```

### 4. 启动银行端

```bash
cd bank-server && mvn spring-boot:run     # 银行端后端
cd bank-web && npm install && npm run dev # 银行端前端
```

### 5. 启动智能服务（可选）

```bash
cd python/price && pip install -r requirements.txt && python app.py       # 价格预测 :5000
cd python/recommend && pip install -r requirements.txt && python app.py   # 融资推荐
```

## 六、时令预定模块（扩展）

农产品按季上市，平台不做「随时下单」，而是按档期放量：农户先设档期，用户付定金锁份额，上市前补尾款，农户按订单采摘。完整设计见 `docs/助农销售平台功能扩展方案-V1.1.docx` 第五章。

**新增 3 张表**（脚本：`sql/ext_seasonal_presale.sql`）

| 表 | 作用 | 关联 |
| --- | --- | --- |
| `tb_season_slot` | 档期：开订 / 截止 / 上市、放量上限、定金比例 | `farmer_name` → `tb_user` |
| `tb_presale_order` | 预定单：份数、定金、尾款、支付与发货状态 | `slot_id` → 档期；`order_id` → `tb_order` |
| `tb_season_subscribe` | 开订提醒订阅 | `slot_id` → 档期 |

**必须守住的三条规则**

1. 不超卖：扣减份额用一条带条件的 `update`（见 SQL 尾部示例），受影响行数为 0 即失败，不做「先查再改」。
2. 不污染主流程：预定单不写入 `tb_order`；尾款结清后才生成正式订单并回填 `order_id`，发货、售后、溯源都走原流程。
3. 状态由时间驱动：开订前只能订阅提醒，截止后不能下单，上市日自动推尾款通知。

## 七、协作约定

| 项目 | 约定 |
| --- | --- |
| 主分支 | `master`，保持随时可运行 |
| 开发分支 | `feat/<模块名>`（如 `feat/user-login`）、`fix/<问题>`、`docs/<文档名>` |
| 提交信息 | `feat: 用户登录接口` / `fix: 订单状态判断错误` / `docs: 需求规格说明书` |
| 合并方式 | 开发分支 → Pull Request → 至少 1 人 review → 合并 master |
| 提交前 | 确认 `node_modules`、`target`、`.idea` 未被提交（已在 `.gitignore` 中忽略） |

## 八、交付物清单

1. 需求规格说明书（含需求跟踪矩阵）
2. 可行性研究报告
3. 概要设计说明书
4. 详细设计报告
5. 数据库设计报告
6. 测试报告
7. 用户使用手册
8. 项目计划书（含项目日程计划表）
9. 答辩 PPT 与项目总结

## 九、说明

- 本仓库初始结构由实训资料包整理而来：`server` / `web` 仅含框架骨架（统一返回体、跨域配置、异常类、路由与状态管理），业务代码需自行实现。
- `bank-server` / `bank-web` 为银行端独立工程，需与主站联合调试。
- 文档请使用 `docs/templates/` 中的学院模板，格式与章节保持与模板一致。
