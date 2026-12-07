# 模板选型

采用 zjh847/campus-secondhand，覆盖商品、订单、消息与后台，技术栈匹配 Spring Boot、Vue 3、MyBatis-Plus 和 JWT。上游要求 MySQL，未提交 SQL 初始化脚本，本地 demo 采用独立 H2 配置，正式开发沿用 MySQL 目标。上游维护和安全状态尚未获得持续维护或完整依赖审计的证据。

候选 https://github.com/Pb-ctrl/Campus_Secondhand 使用 Thymeleaf，接入外部 AI 接口，前端架构差异较大。
候选 https://github.com/Xiaocaidada/Campus-second-hand-trading-platform 的源码许可未确认。
