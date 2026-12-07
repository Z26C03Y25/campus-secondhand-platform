# 开发与部署

容器部署与 H2 快速启动见 [README](../README.md)。

## 独立 MySQL 部署

安装 MySQL 8.4，创建 UTF-8 的 campus_secondhand 库。使用管理员账号按顺序执行部署脚本目录中的 V001、V002、V003、V004。给应用创建独立账号，仅授予该库的 SELECT、INSERT、UPDATE、DELETE 权限。

| 环境变量 | 值 |
| --- | --- |
| SPRING_PROFILES_ACTIVE | mysql |
| CAMPUS_DB_URL | jdbc:mysql://127.0.0.1:3306/campus_secondhand |
| CAMPUS_DB_USER | 应用数据库账号 |
| CAMPUS_DB_PASSWORD | 应用数据库密码 |
| CAMPUS_JWT_SECRET | 至少 64 字节的随机字符串，重启后保持一致 |

PowerShell 使用 `$env:VARIABLE = 'value'` 设置进程环境，Linux 使用 `export VARIABLE='value'`。进入后端目录，执行 `.\mvnw.cmd -B -DskipTests package`（Windows）或 `sh ./mvnw -B -DskipTests package`（Linux），随后运行 `java -jar target/campussecondhand-0.0.1-SNAPSHOT.jar`。

前端执行 `pnpm build` 后，将 dist 交给 Web 服务器，配置 SPA 路由回退并将 /api/ 转发给后端。

## 样本与验收

只在单独的验收库执行 seed__campus_test.sql。为验收库配置独立数据库账号和 JWT 密钥。注册两个账号，卖家发布库存为 3 的商品，买家选择 2 件下单，观察剩余库存为 1。取消符合条件的待支付订单后库存应恢复为 3。订单完成后买家可评价一次。

升级前备份 MySQL。已有库需手动补跑未应用的迁移。
