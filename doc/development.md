# 开发与部署

容器部署与 H2 快速启动见 [README](../README.md)。

## 独立 MySQL 部署

安装 MySQL 8.4，创建 UTF-8 的 campus_secondhand 库。使用管理员账号按顺序执行部署脚本目录中的 V001 至 V008。给应用创建独立账号，仅授予该库的 SELECT、INSERT、UPDATE 权限。

| 环境变量 | 值 |
| --- | --- |
| SPRING_PROFILES_ACTIVE | mysql |
| CAMPUS_DB_URL | jdbc:mysql://127.0.0.1:3306/campus_secondhand |
| CAMPUS_DB_USER | 应用数据库账号 |
| CAMPUS_DB_PASSWORD | 应用数据库密码 |
| CAMPUS_JWT_SECRET | 至少 64 字节的随机字符串，重启后保持一致 |

PowerShell 使用 `$env:VARIABLE = 'value'` 设置进程环境，Linux 使用 `export VARIABLE='value'`。进入后端目录，执行 `.\mvnw.cmd -B -DskipTests package`（Windows）或 `sh ./mvnw -B -DskipTests package`（Linux），随后运行 `java -jar target/campussecondhand-0.0.1-SNAPSHOT.jar`。

前端执行 `pnpm build` 后，将 dist 交给 Web 服务器，配置 SPA 路由回退并将 /api/ 转发给后端。

## 逻辑删除

V008 为商品、分类、订单、消息和收藏增加逻辑删除标记，并为业务表增加拒绝物理 DELETE 的 MySQL 触发器。公告继续通过撤回状态保留。取消收藏后再次收藏会恢复原记录。已删除记录不会通过正常业务查询返回。

现有库升级前备份，并在替换后端前应用 V008。应用数据库账号仅应有 SELECT、INSERT 和 UPDATE 权限。MySQL 管理员应保留给迁移与备份操作。

## 智能辅助和平台审核

发布页可主动获取分类、标签和敏感词建议。分类和标签由发布者确认。后端对实际提交的标题和描述再复核一次，命中词库的商品进入后台待处理队列。首页推荐和 FAQ 的请求失败时，页面分别回退到现有在售商品及静态帮助说明。

学生可在个人中心填写学号或校内邮箱申请认证，在商品详情提交举报。管理后台的「认证、举报与公告」可处理申请、复核商品及发布或撤下公告。学号和邮箱只用于管理员人工核对。评价双方都可在完成订单中提交一次评分和留言。收到的评价可在对应订单查看。

## 样本与验收

只在单独的验收库执行 seed__campus_test.sql。为验收库配置独立数据库账号和 JWT 密钥。注册两个账号，卖家发布库存为 3 的商品，买家选择 2 件下单，观察剩余库存为 1。取消符合条件的待支付订单后库存应恢复为 3。订单完成后买家可评价一次。

升级前备份 MySQL。已有库需手动补跑未应用的迁移。
