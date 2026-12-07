# 校园二手交易平台

Design and Implementation of a Campus Second-hand Trading Platform Based on Spring Boot

面向在校学生的二手交易平台。后端采用 Java 17、Spring Boot 和 MyBatis-Plus，前端采用 Vue 3 和 Vite。持久化部署使用 MySQL，快速体验使用 H2 内存库。

## 已实现功能

- 账号注册与登录、商品发布及编辑、搜索筛选、收藏和浏览历史。
- 多件库存、订单金额计算、待支付订单取消返还库存、支付成功后确认收货。
- 买入与卖出订单、卖家成交历史、订单评价与平均评分。
- 分页会话、商品聊天卡片和图片消息、后台管理及支付宝沙箱接口。
- AI 增强功能的规划见 [推荐系统设计](doc/recommendation-design.md)。

## Windows 和 Linux 持久化部署

安装 Docker Desktop（Windows）或 Docker Engine 与 Compose 插件（Linux）。在仓库根目录复制 `.env.example` 为 `.env`，设置两个不同的数据库密码，并生成至少 64 字节的随机 JWT 密钥。例如使用 `openssl rand -hex 64`；Windows PowerShell 可运行 `[guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')`。

```sh
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

浏览器打开 [本机站点](http://127.0.0.1:8088/)。可通过 [商品接口](http://127.0.0.1:8088/api/products/browse?size=1) 验证前端反向代理和数据库连接。空库可以从注册、发布商品开始验收。

MySQL 数据保存在 Compose 数据卷。初始化脚本只在新数据卷首次启动时执行。已有数据库按文件名顺序应用 [MySQL 迁移](afterend/campussecondhand/src/main/resources/db/mysql)，升级前先备份。使用 `docker compose down` 停止，保留数据。排查用 `docker compose logs --tail=100 db api web`。默认仅绑定回环地址，部署到服务器时由 HTTPS 反向代理转发到 8088。

## 不使用 Docker 快速体验

准备 Java 17、Node.js 24 和 pnpm 11。安装 pnpm 可运行 `npm install -g pnpm@11`。打开两个终端。

终端一进入 `afterend/campussecondhand`，Windows 运行 `.\mvnw.cmd spring-boot:run`，Linux 运行 `sh ./mvnw spring-boot:run`。后端默认监听 8080，演示数据随进程停止清空。

终端二进入 `frontend/campus-secondhand`：

```sh
pnpm install --frozen-lockfile
pnpm dev --host 127.0.0.1 --port 5173
```

打开 [开发站点](http://127.0.0.1:5173/)。需要独立 MySQL 时，参见[开发与部署细节](doc/development.md)。支付宝沙箱需要额外配置，参见[支付宝沙箱验收](doc/alipay-sandbox.md)。

## 目录

| 路径 | 内容 |
| --- | --- |
| `afterend/campussecondhand` | Spring Boot 后端、MySQL 迁移、H2 演示表结构 |
| `frontend/campus-secondhand` | Vue 前端、Vite 配置和容器内 Nginx 配置 |
| `doc` | 开发、支付、技术决策和设计说明 |
| `compose.yaml` | Windows 和 Linux 共用的容器部署入口 |

上游版本、许可证声明及改动来源见 [UPSTREAM.md](UPSTREAM.md)。
