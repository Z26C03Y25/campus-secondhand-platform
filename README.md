# 校园二手交易平台

Design and Implementation of a Campus Second-hand Trading Platform Based on Spring Boot

面向在校学生的二手交易平台。后端采用 Java 17、Spring Boot 和 MyBatis-Plus，前端采用 Vue 3 和 Vite。持久化部署使用 MySQL，快速体验使用 H2 内存库。

## 已实现功能

- 账号注册与登录、商品发布及编辑、搜索筛选、收藏和浏览历史。
- 多件库存、订单金额计算、待支付订单取消返还库存、支付成功后确认收货。
- 买入与卖出订单、卖家成交历史、交易双方评价与平均评分。
- 分页会话、商品聊天卡片和图片消息、校园身份认证、举报复核、公告管理及支付宝沙箱接口。
- 商品分类与标签建议、内容推荐、敏感词提示和人工复核、FAQ 客服。实现与边界见 [推荐系统设计](doc/recommendation-design.md)。

## Windows 和 Linux 持久化部署

准备 Docker Desktop（Windows）或 Docker Engine 和 Compose 插件（Ubuntu 22.04 可参照 [Docker 安装说明](https://docs.docker.com/engine/install/ubuntu/)）。先运行 `docker compose version` 确认 Compose 可用。以下命令均在仓库根目录执行。Linux 若当前用户没有 Docker 权限，给 Docker 命令加 `sudo`。

### 1. 获取源码

```sh
git clone --depth 1 --branch main https://github.com/Z26C03Y25/campus-secondhand-platform.git
cd campus-secondhand-platform
```

公开仓库可直接通过 HTTPS 克隆。如果虚拟机访问 GitHub 时出现 443 超时或 `GnuTLS recv error`，可在宿主机[下载 main 源码 ZIP](https://github.com/Z26C03Y25/campus-secondhand-platform/archive/refs/heads/main.zip)再传入虚拟机，进入包含 `compose.yaml` 的解压目录。若已配置 GitHub SSH 密钥，也可以通过 SSH 克隆。使用自定义文件名的密钥时，需显式指定，例如：

```sh
GIT_SSH_COMMAND="ssh -i $HOME/.ssh/campus_deploy -o IdentitiesOnly=yes" \
  git clone --depth 1 --branch main git@github.com:Z26C03Y25/campus-secondhand-platform.git
```

### 2. 创建本地环境配置

Linux 首次部署可直接生成随机凭据。已有 `.env` 时保留原密码和 JWT 密钥。

```sh
if [ ! -e .env ]; then
  (
    umask 077
    {
      printf 'MYSQL_ROOT_PASSWORD=%s\n' "$(openssl rand -hex 24)"
      printf 'CAMPUS_DB_PASSWORD=%s\n' "$(openssl rand -hex 24)"
      printf 'CAMPUS_JWT_SECRET=%s\n' "$(openssl rand -hex 64)"
      printf 'CAMPUS_WEB_PORT=8088\n'
    } > .env
  )
fi
```

Windows PowerShell 首次部署执行 `Copy-Item .env.example .env`，然后编辑 `.env`，填写两个不同的数据库密码，并用 `[guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')` 生成 JWT 密钥。配置和凭据只保留在部署机器上。

### 3. 启动和验收

```sh
docker compose config --quiet &&
docker compose up -d --build &&
docker compose ps
```

在运行 Docker 的机器打开 [项目页面](http://127.0.0.1:8088/)。Ubuntu 终端也可以验证页面和数据库接口：

```sh
curl -fsS -o /dev/null -w 'HTTP %{http_code}\n' http://127.0.0.1:8088/
curl -fsS 'http://127.0.0.1:8088/api/products/browse?size=1'
```

页面应返回 HTTP 200，商品接口应返回 `"code":200`。新库的在售商品列表为空，可以注册并发布一件商品验收。

如果项目跑在 Ubuntu 虚拟机，Windows 浏览器访问时，在 PowerShell 执行以下命令。替换为自己的 SSH 用户和虚拟机 IP，并保持窗口开启。

```powershell
ssh -N -o ExitOnForwardFailure=yes -L 127.0.0.1:18088:127.0.0.1:8088 用户名@虚拟机IP
```

然后打开 [Windows 访问地址](http://127.0.0.1:18088/)。如果在 `.env` 修改过 `CAMPUS_WEB_PORT`，同步修改命令中虚拟机端口及虚拟机内的验收地址。

### 4. 初始化管理员

新数据库从网页注册一个专用账户，例如 `campus_admin`，然后在部署机器连接数据库。命令提示的密码是 `.env` 中的 `MYSQL_ROOT_PASSWORD`。

```sh
docker compose exec db mysql -u root -p campus_secondhand
```

在 MySQL 中执行以下语句。若注册时使用了其他账号，两处都替换为该用户名。

```sql
UPDATE users SET role = 1
WHERE username = 'campus_admin' AND status = 1 AND deleted = 0;

SELECT username, role, status
FROM users WHERE username = 'campus_admin';
```

确认 `role = 1` 后，退出网页并重新登录，再访问 `/admin`。登录使用注册时设置的网站密码。

### 常见部署问题

| 现象 | 处理 |
| --- | --- |
| APT 提示 `dpkg was interrupted` | 先执行 `sudo dpkg --configure -a`。若仍有依赖问题，先用 `apt-get -s --fix-broken install` 预览，确认未计划移除意外的软件包后再修复。 |
| Docker Hub 超时或拒绝连接 | 先测试能从部署网络访问的镜像代理。DaoCloud 在本次 Ubuntu 虚拟机上成功拉取 MySQL，其他网络环境需实测。 |
| 前后端构建卡在 `FROM` 或 `load metadata` | 检查报错中的基础镜像。若卡在 `mvn` 或 `pnpm install`，检查构建环境到 Maven 或 npm 仓库的连接。 |
| 页面打不开或接口失败 | 运行 `docker compose ps -a` 和 `docker compose logs --tail=100 db api web`，先确认数据库和后端已启动，再检查端口和 SSH 转发。 |

以本次实测的 DaoCloud 为例，可单独拉取 MySQL 并打回 Compose 使用的标签：

```sh
docker pull docker.m.daocloud.io/library/mysql:8.4 &&
docker tag docker.m.daocloud.io/library/mysql:8.4 mysql:8.4
```

如果还要全局加速，在 Linux 的 `/etc/docker/daemon.json` 中合并 `"registry-mirrors": ["https://docker.m.daocloud.io"]`，保留已有配置。使用 `dockerd --validate --config-file=/etc/docker/daemon.json` 校验，通过后执行 `sudo systemctl restart docker`。用 `docker info --format '{{json .RegistryConfig.Mirrors}}'` 核对生效地址。Docker Desktop 可在 **Settings → Docker Engine** 中添加相同设置。全局加速配置下，Compose 继续使用原镜像名。

MySQL 数据保存在 Compose 数据卷。初始化脚本只在新数据卷首次启动时执行。已有数据库按文件名顺序应用 [MySQL 迁移](afterend/campussecondhand/src/main/resources/db/mysql)，升级前先备份。运行 `docker compose down` 停止服务并保留数据。默认仅绑定回环地址，需要对外服务时可通过 HTTPS 反向代理转发。

## Ubuntu 后续自动更新

脚本用于通过 Git 克隆、使用默认 Compose 项目名部署的实例。ZIP 部署可以运行网站，如需自动更新，请使用 Git 克隆目录，并保留原有 `.env` 和 Compose 数据卷。执行用户需要能访问 Docker，并能非交互地读取仓库。

先在虚拟机手动运行一次，确认能拉取代码并通过接口检查：

```sh
cd /root/project/campus-secondhand-platform
# 如果 origin 使用 SSH 且之前用的是自定义部署密钥，先设置本仓库的 SSH 命令
# git config --local core.sshCommand 'ssh -i /root/.ssh/campus_deploy -o IdentitiesOnly=yes'
bash scripts/update.sh
```

脚本仅快进更新 `main`，发现本地源码改动或分支分叉会中止。新镜像构建成功后，如果存在数据库迁移，脚本会暂时停止前后端，导出数据库备份，按版本依次迁移，然后重建前后端容器并验证商品接口。没有待执行迁移时，脚本无需停服做数据库变更。备份默认放在 `.git/campus-backups/`，可通过 `CAMPUS_BACKUP_DIR` 指定其他目录。

手动验收通过后，可用 `crontab -e` 加入以下任务，每天凌晨 3:15 检查更新。示例按 root 部署路径编写，实际路径不同时请替换。维护期间可暂时停用这条任务。

```cron
15 3 * * * /bin/bash /root/project/campus-secondhand-platform/scripts/update.sh >> /root/campus-update.log 2>&1
```

检查运行日志用 `tail -n 80 /root/campus-update.log`。前后端版本来自同一个提交，数据库数据继续使用已有数据卷。

### 修改数据库结构

- 在 [迁移目录](afterend/campussecondhand/src/main/resources/db/mysql) 新增编号递增的 SQL，例如 `V005__add_example_column.sql`。已应用的脚本保持原样，需要修正时追加新版本。
- 脚本使用 `campus_schema_history` 记录已执行版本及校验值。现有部署首次运行会登记并重跑可重复执行的 V001–V008，后续运行跳过已登记版本。
- 有新增迁移时，全新安装也应运行一次 `bash scripts/update.sh`。现有 Compose 的首次建库脚本覆盖 V001–V008，更新脚本会执行后续版本。
- MySQL 的部分结构变更会隐式提交。迁移失败后，脚本会停止自动重试，并记录出错脚本及备份位置。先核对数据库实际状态，按需恢复备份或修复，再由维护者清理 `.git/campus-migration-in-progress` 后重试。切回旧代码并不会自动恢复旧表结构。


## 可选模型接入

默认使用本地规则与 FAQ。使用阿里云百炼中国内地（华北 2，北京）按量付费服务时，在根目录本地 `.env` 中设置：

```dotenv
CAMPUS_AI_ENDPOINT=https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions
CAMPUS_AI_API_KEY=
CAMPUS_AI_MODEL=qwen4-max
```

在百炼控制台创建对应地域的按量付费 API Key，填入本机 `.env`，然后执行 `docker compose up -d --build api`。使用业务空间专属域名时，以控制台显示的兼容接口地址为准，填写完整的 `/chat/completions` 地址。原生部署可给后端进程设置同名变量。密钥仅保存在部署机器。[百炼兼容接口文档](https://help.aliyun.com/zh/model-studio/compatibility-of-openai-with-dashscope)

仅登录用户主动请求建议或问答时调用模型。发送商品标题与描述，或用户输入的客服问题，以及分类或 FAQ 主题选项。商品建议由发布者确认，客服以平台 FAQ 正文回答。模型超时、异常或配置缺失时使用本地规则，敏感词审核、推荐排序和交易在本地执行。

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
