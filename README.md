# xuecheng-plus-study

学成在线（xuecheng-plus）微服务学习项目。Spring Boot 2.3.7 + Spring Cloud Hoxton.SR9 + Spring Cloud Alibaba 2.2.6，Nacos 注册中心，MySQL 8，Nginx 托管前端静态资源。

## 模块

| 模块 | 说明 | 端口 |
|---|---|---|
| `xuecheng-plus-parent` | 父工程，统一依赖版本 | - |
| `xuecheng-plus-content` | 内容管理（`content-api`） | 63040 |
| `xuecheng-plus-auth` | 认证授权（`auth-api`） | 63070 |
| `xuecheng-plus-gateway` | 网关（`xuecheng-gateway`） | 63010 |
| `web/portal` | 门户静态站（Nginx 托管） | 8602 |
| `web/admin` | 运营后台（Vue 3 + TS） | - |

## 基础设施

```bash
docker compose --env-file .env.mysql up -d
```

包含 MySQL（`127.0.0.1:13306`）与 Nacos（`127.0.0.1:8848`）。`compose.yaml` 中的密码通过 `.env.mysql` 注入，该文件不入库。

首次建库可参考 `infra/mysql/sql/` 下的脚本，`xc_users` 库还需要为账号服务单独授权数据库用户。

## 启动服务

前置：Nacos 已启动。

```bash
# 内容服务（63040）
mvn -pl xuecheng-plus-content/xuecheng-plus-content-api spring-boot:run

# 认证服务（63070）
mvn -pl xuecheng-plus-auth spring-boot:run

# 网关（63010）
mvn -pl xuecheng-plus-gateway spring-boot:run
```

启动后可访问各服务的健康检查：

```bash
curl http://127.0.0.1:63070/auth/actuator/health
curl http://127.0.0.1:63010/content/health
```

## 前端

```bash
docker compose --env-file .env.mysql up -d portal   # 门户，http://127.0.0.1:8602
```

Nginx 配置见 `infra/nginx/portal.conf`，其中通过 `sub_filter` 把后端的 `www.xuecheng-plus.com` / `teacher.xuecheng-plus.com` 域名重写到本地地址。

运营后台 `web/admin` 为 Vue CLI 工程，需先 `npm install` 再 `npm run build` 产出 `dist`。
