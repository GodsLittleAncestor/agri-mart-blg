# 融销通 · 助农销售平台（agri-mart-BLG）

> 宜宾学院 计算机学院 2024 级秋季实训项目
> 技术栈：Spring Boot 3.2.3 + JDK 17 + MyBatis + MySQL 8 + Vue 3 + Vite + Element Plus
> 架构：B/S，只做 PC 浏览器端

---

## 一、现在有什么

| 层 | 内容 | 状态 |
| --- | --- | --- |
| 数据库 | 26 张业务表（原有 16 + 扩展 10）+ 行情表 `tb_price`（16 万条） | ✅ 已导入本机 MySQL 3306 |
| 后端 | 12 个业务模块、约 80 个接口，`mvn compile` / `package` 通过 | ✅ 可编译 |
| 前端 | 主站 24 个页面（含后台 4）+ 银行端 2 个页面，共 26 个 | ✅ `npm run build` 通过 |
| 运行时联调 | 连接本机 MySQL（3306，root/root）跑通：登录、预定、尾款转单、溯源、审核、营养、贷款、行情 | ✅ 32 项冒烟全过 |

## 二、目录结构

```text
agri-mart-blg/
├── sql/
│   ├── 01_base.sql           原有 16 张表 + 测试数据
│   ├── 02_ext_tables.sql     扩展 10 张表 + 2 个字段（溯源/时令/资质/主页/营养）
│   ├── 03_seed_demo.sql      演示数据（账号、档期、批次、作品、营养库等）
│   ├── 04_images.sql         把商品图/头像/封面/节点图指向 upload 目录
│   └── tb_price.sql          价格预测数据集（可选，20 万条）
├── server/                   Spring Boot 主站后端（端口 9090）
│   └── src/main/java/com/qst/crop/
│       ├── common/           统一返回、分页、全局异常
│       ├── config/           跨域、拦截器、静态资源、Jackson
│       ├── security/         JWT、登录上下文、角色注解
│       ├── entity/           22 个实体
│       ├── mapper/           MyBatis 接口（XML + 注解）
│       └── module/           auth/product/season/trace/farmer/feed/trade/
│                             finance/nutrition/knowledge/admin/upload
├── web/                      主站前端（Vue3 + Element Plus）
│   └── src/
│       ├── api/              axios 封装（自动带 token、统一错误提示）
│       ├── layout/           PC 布局 / 后台布局
│       ├── views/            16 个页面
│       └── router/           路由与登录守卫
├── upload/                   演示图片（商品图、头像、主页封面、溯源节点图）
├── bank-web/                 银行端前端（独立应用，端口 5174，只看本行申请）
├── python/                   价格预测 / 融资推荐（扩展，可选启动）
└── docs/                     方案与可行性报告
```

## 三、启动步骤

### 1. 启动 MySQL

Windows 上如果服务没开（需要管理员权限）：

```bat
net start MySQL80
```

或用「服务」面板启动 `MySQL80`。

### 2. 导入数据库

```bat
mysql -uroot -proot < sql\01_base.sql
mysql -uroot -proot < sql\02_ext_tables.sql
mysql -uroot -proot < sql\03_seed_demo.sql
mysql -uroot -proot < sql\04_images.sql
mysql -uroot -proot rongxiaotong < sql\tb_price.sql
```

> `02_ext_tables.sql` 里有 3 个 `ALTER TABLE`，**只能执行一次**；要重跑请先删库重建。
> `tb_price.sql` 是行情数据（16 万条），只影响「行情」页，可选导入。
> 数据库账号见 `server/src/main/resources/application.yml`，当前为 `root / root`。

### 3. 启动后端

```bat
cd server
mvn spring-boot:run
```

启动后接口地址：<http://localhost:9090/api>

### 4. 启动前端

```bat
cd web
npm install
npm run dev
```

打开 <http://localhost:5173>

### 5. 启动银行端

```bat
cd bank-web
npm install
npm run dev
```

打开 <http://localhost:5174>，用银行账号登录（见下表）。

### 6. 演示账号（密码统一 `123456`）

| 账号 | 身份 | 能演示什么 |
| --- | --- | --- |
| `laoli` | 农户（A 级） | 发布商品、设档期、录溯源节点、发作品 |
| `wangya` | 农户（B 级） | 同上，含一个待审核批次 |
| `zhangsan` | 买家 | 预定付定金、补尾款、看营养卡片 |
| `admin` | 管理员 | 待办中心、审核、看板、贷款审批 |
| `expert01` | 专家 | 回答问题、写农技文章 |
| `bank_yb` | 农商行账号 | 银行端登录，只看本行申请、审批、放款 |
| `bank_ny` | 农行账号 | 同上，数据按 `bank_id` 隔离 |

## 四、演示动线（答辩照着走）

1. **时令**：首页看档期卡（倒计时、剩余份额）→ 点进商品
2. **商品详情**：本季档期卡 → 立即预定 → 付定金 → 跳「我的」
3. **我的**：预定单显示「已定金」→ 补尾款 → 自动生成正式订单
4. **溯源**：商品详情的「产地溯源」→ 查看完整溯源（地图 + 气候 + 8 节点时间轴）
5. **农户主页**：作品流 → 作品挂货 → 进商品
6. **工作台**（`laoli` 登录）：发布商品 → 设档期 → 建溯源批次 → 录 8 个节点 → 提交审核
7. **后台**（`admin` 登录）：待办中心 → 审核档期 / 批次 / 认证 → 数据看板
8. **助农金融**：`laoli` 提交贷款申请 → 后台「贷款审批」通过

## 五、接口一览（主要）

```text
POST /api/auth/login | /register        登录、注册
GET  /api/auth/me                       当前用户

GET  /api/product/list | /detail/{id}   商品列表与详情（公开）
POST /api/product/publish               农户发布商品
GET  /api/product/my                    我发布的商品

GET  /api/season/calendar               时令日历（公开）
GET  /api/season/detail/{id}            档期详情（公开）
POST /api/season/slot                   农户设档期
POST /api/season/presale                预定（原子扣减份额）
POST /api/season/presale/{id}/deposit   付定金
POST /api/season/presale/{id}/balance   补尾款并转正式订单
GET  /api/season/my                     我的预定
POST /api/season/audit                  管理员审核档期

GET  /api/trace/view/{batchNo}          完整溯源（公开）
GET  /api/trace/summary/{orderId}       详情页摘要（公开）
POST /api/trace/batch | /node           农户建批次、录节点
POST /api/trace/batch/{id}/submit       提交审核
POST /api/trace/audit                   管理员审核

GET  /api/farmer/home/{name}            农户主页（公开）
POST /api/farmer/profile                提交资质档案并评级
GET  /api/farmer/recommend              按等级推荐贷款产品

GET  /api/feed/list | /detail/{id}      作品流（公开）
POST /api/feed/publish                  发布作品（可挂 2 个商品）

GET  /api/cart/list                     购物车
POST /api/trade/checkout                结算下单
GET  /api/nutrition/advice/{purchaseId} 营养卡片

GET  /api/finance/products              贷款产品（公开）
POST /api/finance/apply                 提交贷款申请
GET  /api/admin/dashboard | /todo       管理后台
```

## 六、关键设计（答辩口径）

1. **只加表不改表**：原有 16 张表零改动，扩展 10 张表 + 2 个字段，任何一块都能单独回退。
2. **防超卖靠一条 SQL**：`UPDATE ... SET sold = sold + n WHERE ... AND sold + n <= quota`，影响行数为 0 即失败，不做「先查再改」。
3. **预定不污染主流程**：预定单独立建表，尾款结清后才生成 `tb_order` 并回填 `order_id`。
4. **溯源是产地档案**：8 类节点 + 地图 + 气候，农户录入、平台审核；不宣称绝对真实，页面标注内容来源。
5. **资质等级可解释**：面积 / 年限 / 保险 / 产值 / 负债五项加权，页面能展开评分明细。
6. **营养数值不交给模型**：先查营养库算数值，再用规则生成文案，输出带免责声明。

## 七、已知简化

| 项 | 简化方式 |
| --- | --- |
| 支付 | 模拟支付，点一下即成功，不接支付宝 |
| 地图 | 产地用渐变占位块展示，未接高德 key（后端预留 `app.map.amap-key`） |
| 银行端 | 已独立（`bank-web` + `/api/bank/**`），与主站共用 9090 后端、账号体系统一用 `tb_bank_user` |
| 行情看板 | 仅保留 `python/price` 服务与 `sql/tb_price.sql` 数据，未接入前端页面 |
| 图片 | 演示数据用 `/upload/...` 路径，实际文件需自行上传 |
| 专家预约下乡 | 未实现，只做公开提问 |

## 八、文档

- `docs/助农销售平台功能扩展方案-V1.1.docx`
- `C:\Users\LHxHL\Desktop\实训\REMINDER.md`（进度与决策备忘）


## 九、备注

- 开发阶段曾用项目内的独立 MySQL 实例（`.mysql-data`，端口 3307）做联调，现已切回系统 MySQL（3306，`root/root`）；该目录已删除，不影响运行。
- 接口冒烟测试覆盖 32 项（公开接口 17、鉴权接口 12、安全隔离 3），全部通过。


## 十、图片素材

演示图片已从实训包 `项目素材（学生用）\前端图片素材` 里挑选并放进 `upload/`：

| 目录 | 内容 |
| --- | --- |
| `upload/product/` | 4 个在售商品的实拍图（竹林、采茶、水果） |
| `upload/avatar/` | 农户/买家的头像 |
| `upload/banner/` | 首页 banner、农户主页封面 |
| `upload/feed/` | 作品封面 |
| `upload/trace/` | 溯源节点配图 |

图片通过 `app.upload-path` 映射，访问方式是 `http://localhost:9090/upload/...`。
**换电脑时只需改 `application.yml` 里这一行**：

```yaml
app:
  upload-path: C:/Users/LHxHL/Desktop/agri-mart-blg/upload   # 改成你的路径
```
