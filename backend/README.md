# Blog Platform

一个前后端分离的个人博客平台。后端基于 Spring Boot 3 提供 REST API、JWT 登录认证、文章/文件资源管理、评论点赞、站内消息、验证码、翻译、图片搜索和 WebSocket 通知能力；前端配套 `vue3-blog-platform-1.0.0.1-Online`，基于 Vue 3 + Vite + TypeScript 构建。

## 项目组成

```text
java-blog-paltform-1.0.0.1-Online      # Spring Boot 后端服务
vue3-blog-platform-1.0.0.1-Online      # Vue 3 前端项目
```

## 功能特性

- 用户注册、登录、JWT 鉴权、个人资料维护、头像和主页背景上传
- 文章发布、草稿保存、详情展示、分类/标签检索、浏览量和点赞统计
- 文件资源上传、资源列表、详情页、分类、标签、阅读量和点赞
- 评论、回复、评论点赞与审核
- 管理端文章/文件审核、用户管理、消息广播
- 站内消息与 WebSocket 实时通知
- 邮箱验证码、找回密码、图形验证码
- Pexels 背景图片检索、腾讯云 COS 文件存储
- 有道翻译接口集成

## 技术栈

### 后端

- Java 17
- Spring Boot 3.2.0
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Data Redis
- Spring WebSocket
- MySQL
- Redis
- JWT
- Lombok
- Tencent COS SDK

### 前端

- Vue 3
- Vite
- TypeScript
- Vue Router
- Axios
- TipTap 富文本编辑器
- Font Awesome
- SockJS + STOMP

## 环境要求

- JDK 17+
- Maven 3.8+，也可以直接使用项目内置的 `mvnw`
- MySQL 8.x
- Redis 5+
- Node.js `^20.19.0 || >=22.12.0`
- npm

## 后端启动

1. 创建数据库：

```sql
CREATE DATABASE blogplatform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改本地配置：

后端默认端口为 `8080`。本地开发配置位于：

```text
src/main/resources/application-local.yml
```

默认本地连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blogplatform?useUnicode=true&characterEncoding=utf8&connectionCollation=utf8mb4_unicode_ci&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
server:
  port: 8080
```

3. 配置环境变量：

生产或联调环境建议通过 `.env` 或系统环境变量维护敏感配置，不要把真实密钥提交到 GitHub。

```env
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_jwt_secret
MAIL_HOST=your_mail_account
MAIL_PASSWORD=your_mail_auth_code
COS_SECRET_ID=your_tencent_cos_secret_id
COS_SECRET_KEY=your_tencent_cos_secret_key
PEXELS_API_KEY=your_pexels_api_key
YOUDAO_APP_KEY=your_youdao_app_key
YOUDAO_SECRET_KEY=your_youdao_secret_key
AMAP_API_KEY=your_amap_api_key
```

4. 启动服务：

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

启动成功后，后端接口地址为：

```text
http://localhost:8080
```

## 前端启动

进入前端项目目录：

```bash
cd ../vue3-blog-platform-1.0.0.1-Online
npm install
npm run dev
```

前端默认运行在：

```text
http://localhost:5173
```

前端 Vite 已配置开发代理，会把以下请求转发到后端 `http://localhost:8080`：

- `/api`
- `/userPost`
- `/fileCategories`
- `/pexels`
- `/ws`
- `/updateBackUrl`

## 前端页面路由

| 路径 | 页面 |
| --- | --- |
| `/` | 首页 |
| `/login` | 登录 |
| `/register` | 注册 |
| `/forgot-password` | 找回密码 |
| `/me` | 个人中心 |
| `/users/:userId` | 他人主页 |
| `/articles` | 文章列表 |
| `/articles/:articleId` | 文章详情 |
| `/postblog` | 发布文章 |
| `/files` | 文件资源列表 |
| `/files/:fileId` | 文件详情 |
| `/postfile` | 发布文件资源 |
| `/messages` | 站内消息 |
| `/links` | 友情链接 |
| `/admin` | 管理后台 |
| `/openclaw` | OpenClaw 页面 |

其中 `/me`、`/postblog`、`/postfile`、`/messages`、`/openclaw` 需要登录；`/admin` 需要管理员权限。

## 主要接口模块

| 模块 | 接口前缀 | 说明 |
| --- | --- | --- |
| 用户 | `/api/users`、`/userPost` | 注册、登录、用户信息、头像、背景、密码重置 |
| 文章 | `/api/articles` | 文章发布、查询、搜索、统计、审核 |
| 文章分类 | `/api/categories` | 分类列表与管理 |
| 标签 | `/api/tags` | 标签查询与批量创建 |
| 评论 | `/api/comments` | 评论、回复、点赞、审核 |
| 点赞 | `/api/likes` | 文章点赞查询与切换 |
| 文件资源 | `/api/files` | 文件上传、查询、标签、点赞、审核 |
| 文件分类 | `/fileCategories` | 文件分类查询 |
| 文件扩展名 | `/api/file-extensions` | 文件类型配置 |
| 消息 | `/api/messages` | 站内消息、已读、删除、广播 |
| 文章日志 | `/api/article-logs` | 最近浏览、文章/用户日志 |
| 验证码 | `/api/captcha` | 图形验证码生成与校验 |
| 翻译 | `/api/translate` | 文本翻译 |
| 举报/反馈 | `/api/submit` | 用户提交反馈或举报 |
| 图片 | `/pexels` | Pexels 图片搜索与获取 |
| WebSocket | `/ws` | SockJS/STOMP 实时消息 |

## 构建部署

### 后端打包

```bash
./mvnw clean package -DskipTests
```

生成的 Jar 位于：

```text
target/
```

运行：

```bash
java -jar target/blog-0.0.1-SNAPSHOT.jar
```

### 前端打包

```bash
cd ../vue3-blog-platform-1.0.0.1-Online
npm run build
```

构建产物位于：

```text
dist/
```

部署时可以将 `dist` 放到 Nginx，并把 `/api`、`/userPost`、`/fileCategories`、`/pexels`、`/ws` 等路径反向代理到后端服务。

## GitHub 上传建议

上传前建议确认以下目录和文件不要提交：

```text
target/
output/
.idea/
.vscode/
node_modules/
dist/
.env
```

后端当前仓库已包含 `.gitignore`，如果前后端分开上传，前端仓库也需要保留自己的 `.gitignore`。

推荐提交步骤：

```bash
git init
git add .
git commit -m "docs: add project readme"
git branch -M main
git remote add origin https://github.com/your-username/your-repo.git
git push -u origin main
```

如果后端和前端分别放在两个 GitHub 仓库，可以在 README 中补充前端仓库地址；如果放在同一个仓库，建议整理为：

```text
blog-platform/
├── backend/
└── frontend/
```

## 注意事项

- `application.yml` 中使用了 `mysql`、`redis` 作为服务名，更适合 Docker 或服务器环境；本地开发建议使用 `application-local.yml`。
- JWT、邮箱授权码、腾讯云 COS、Pexels、有道翻译等密钥不要提交到公开仓库。
- 首次运行前请确保 MySQL 和 Redis 已启动。
- 如果文件上传、头像、背景图不可用，请优先检查腾讯云 COS 配置。
- 如果前端接口请求失败，请检查 Vite 代理、后端端口 `8080` 和跨域配置。
