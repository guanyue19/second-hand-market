# 校园二手商品交易平台

基于 Spring Boot + Vue 3 + MyBatis Plus + MySQL 的前后端分离校园二手交易系统。

## 技术栈

- 后端：Spring Boot 3.3.5、JDK 17+、MyBatis Plus 3.5.7、MySQL 8.0、JWT（jjwt）、Spring AOP
- 前端：Vue 3、Vite、Element Plus、Axios、Pinia、Vue Router

## 目录结构

```
second-hand-market/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
├── sql/
│   ├── schema.sql    # 建库建表脚本
│   └── data.sql      # 初始化数据（演示账号 + 商品）
└── README.md
```

## 运行步骤

### 一键启动（推荐）

双击项目根目录下的 `start-all.bat`，脚本会自动完成：启动 MySQL → 检查并初始化数据库 → 启动后端（8081）→ 启动前端（5173）→ 打开浏览器。

- 停止服务：双击 `stop-all.bat`
- 运行日志：`.run/backend.log`、`.run/frontend.log`
- 数据库 root 密码默认按 `root` 处理，如与你的 MySQL 不同，请修改 `start-all.ps1` 中的 `$dbPassword` 变量

首次运行前请确认：MySQL 8.0 已安装并启动、本机 `JAVA_HOME` 指向 JDK 17 及以上。

### 1. 准备数据库（MySQL 8.0）

1. 启动本地 MySQL，确保 root 用户可登录（默认密码在 `backend/src/main/resources/application.yml` 中为 `root`，请按需修改）。
2. 依次执行：
   - `sql/schema.sql`（创建数据库 `2024011358` 与全部表）
   - `sql/data.sql`（插入演示账号与商品）
   - `sql/more_data.sql`（扩充更多品类、商品、第二个商家与评价，可重复执行）

### 2. 启动后端

```bash
cd backend
mvn -DskipTests package
java -jar target/second-hand-market-1.0.0.jar
```

后端默认运行在 `http://localhost:8081`（若本机 8080 被其他程序占用，可在此处改成空闲端口）。首次启动会自动创建 `./upload` 目录用于保存上传的图片。

注意：本项目基于 Spring Boot 3.3 / JDK 17+，请使用 JDK 17 及以上版本运行（`java -version` 确认不是 JDK 11）。如果 PATH 里的 `java` 是 11，请用 JDK 21 的完整路径运行，例如 `"%JAVA_HOME%\bin\java" -jar target\second-hand-market-1.0.0.jar`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。开发服务器已把 `/api` 与 `/upload` 代理到 `http://localhost:8081`。

## 演示账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 商家 | merchant | 123456 |
| 普通用户 | student | 123456 |

## 已实现功能

- 注册/登录（随机图片验证码），商家注册需上传营业执照与身份证，管理员审核后生效
- 三角色（普通用户 / 商家 / 管理员）权限控制（JWT + 拦截器 + AOP 注解鉴权）
- 商家发布/下架商品（多图、价格、数量、新旧程度、是否议价），管理员审核商品
- 商品搜索、按价格/销量/好评率排序、店铺维度展示
- 购物车（多商家商品）、一键下单（余额扣减 + 中间账户冻结 + 库存锁定，乐观锁防超卖）
- 确认收货结算（按商家等级费率扣手续费、货款入商家钱包、1 元=1 积分）
- 7 天未确认收货自动结算（`@Scheduled` 定时任务）
- 收货后 24 小时内申请退货，商家审核通过后退款并恢复库存
- 商品评价（文字 + 五星）、商家服务评价（好评率）
- 钱包与积分（管理员充值、100 积分抵扣 1 元）
- 后台管理：用户审核/充值/设置商家等级、商品审核

可选功能（首页轮播、限时封禁、拉黑）已在数据库与报告中预留，未在当前代码中实现。

## 关键设计说明

- **中间账户资金托管**：下单时通过 `walletService.freeze` 扣减买家余额并记录“冻结”流水，确认收货后 `walletService.settle` 按商家等级费率结算并记录收入/手续费流水。
- **库存不超卖**：`ProductMapper.lockStock` 使用带 `stock >= qty` 条件的 UPDATE 乐观锁 + 事务。
- **复杂查询**：商品搜索通过 `ProductMapper.xml` 的 `resultMap` 多表关联商家信息并聚合好评率，排序字段在 Service 层做白名单校验。
- **AOP**：`OperationLogAspect` 记录操作日志，`AdminCheckAspect` 实现 `@RequireAdmin` 权限校验。

## 后端验证

```bash
cd backend
mvn test
```

包含费率计算单元测试与基于 H2 内存库的 Spring 容器装配冒烟测试。
