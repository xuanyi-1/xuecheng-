# xuecheng-plus-study

学成在线（xuecheng-plus）微服务学习项目。使用 Spring Boot 2.3.7、Spring Cloud Hoxton.SR9 和 Spring Cloud Alibaba 2.2.6。MyBatis-Plus 3.4.1 负责数据访问，MySQL 8 存储数据，Nacos 提供服务注册，Nginx 托管学生门户。

## 模块

| 模块 | 说明 | 端口 |
|---|---|---|
| `xuecheng-plus-parent` | 父工程，统一依赖版本 | - |
| `xuecheng-plus-content` | 内容管理（`content-api`） | 63040 |
| `xuecheng-plus-auth` | 认证授权（`auth-api`） | 63070 |
| `xuecheng-plus-gateway` | 网关（`xuecheng-gateway`） | 63010 |
| `web/portal` | 门户静态站（Nginx 托管） | 8602 |
| `web/admin` | 机构管理端（Vue 2 + TypeScript） | 8601 |

## 基础设施

```bash
docker compose --env-file .env.mysql up -d
```

包含 MySQL（`127.0.0.1:13306`）与 Nacos（`127.0.0.1:8848`）。`compose.yaml` 中的密码通过 `.env.mysql` 注入，该文件不入库。

首次建库和已有数据库升级见 [第 2 课](#第-2-课--mysql-与-mybatis-plus)。

## 启动服务

从根目录打包。下面以 macOS 为例。其他环境将 `JAVA_HOME` 指向本机 JDK 8。

```bash
export JAVA_HOME="$(/usr/libexec/java_home -F -v 1.8.0)"
mvn -s .mvn/settings.xml package
```

三个 Java 服务分别在不同终端启动。每个终端从项目根目录执行，并先设置上面的 `JAVA_HOME`。先启动内容和账号服务，等 Nacos 将 `content-api` 和 `auth-api` 标为健康，再验收网关路由。

```bash
# 内容服务（63040），启用本地机构课程管理
export XC_CONTENT_DB_PASSWORD="$(sed -n 's/^XC_CONTENT_DB_PASSWORD=//p' .env.mysql)"
export XC_AUTH_JWT_SECRET="$(sed -n 's/^XC_AUTH_JWT_SECRET=//p' .env.mysql)"
(cd xuecheng-plus-content/xuecheng-plus-content-api &&
  "$JAVA_HOME/bin/java" -jar target/xuecheng-plus-content-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=local)
```

```bash
# 账号服务（63070），启用本地注册练习
export XC_AUTH_DB_PASSWORD="$(sed -n 's/^XC_AUTH_DB_PASSWORD=//p' .env.mysql)"
export XC_AUTH_JWT_SECRET="$(sed -n 's/^XC_AUTH_JWT_SECRET=//p' .env.mysql)"
(cd xuecheng-plus-auth &&
  "$JAVA_HOME/bin/java" -jar target/xuecheng-plus-auth-0.0.1-SNAPSHOT.jar --spring.profiles.active=local)
```

```bash
# 网关（63010）
"$JAVA_HOME/bin/java" -jar xuecheng-plus-gateway/target/xuecheng-plus-gateway-0.0.1-SNAPSHOT.jar
```

从门户检查两个服务的数据源，响应的 `components.db.status` 应为 `UP`。

```bash
curl -fsS http://127.0.0.1:8602/api/content/actuator/health
curl -fsS http://127.0.0.1:8602/api/auth/actuator/health
```

## 前端

```bash
docker compose --env-file .env.mysql up -d portal   # 门户，http://127.0.0.1:8602
```

Nginx 配置见 `infra/nginx/portal.conf`，其中通过 `sub_filter` 把后端的 `www.xuecheng-plus.com` / `teacher.xuecheng-plus.com` 域名重写到本地地址。

机构管理端使用 Vue CLI 4，开发入口为 `http://127.0.0.1:8601/`。`serve:local` 把 `/api` 转发到本机网关 `http://127.0.0.1:63010`。在项目根目录打开一个新终端运行下面的命令。

```bash
cd web/admin
npm ci --legacy-peer-deps --no-audit --no-fund --registry=https://registry.npmjs.org
npm run serve:local
```

使用 Node.js 20 打包管理端时，在 `web/admin` 运行 `NODE_OPTIONS=--openssl-legacy-provider npm run build`。

## 课程教程

### 第 1 课 · Git、JDK 8 与 Maven 父工程

1. 用 `git --version`、`java -version`、`mvn -version` 检查环境。macOS 上先执行 `export JAVA_HOME="$(/usr/libexec/java_home -F -v 1.8.0)"`，用 `"$JAVA_HOME/bin/javac" -version` 确认选择的是完整的 JDK，Maven 的 Java version 应为 1.8。在 IDEA 中用根目录的 `pom.xml` 导入，Project SDK 和 Maven Runner JRE 都选 JDK 8。
2. 先写 [父 POM](xuecheng-plus-parent/pom.xml)，让 Spring Boot parent 管理基础依赖，再用 Spring Cloud 与 Spring Cloud Alibaba BOM 约束微服务组件版本。然后在 [根 POM](pom.xml) 用 `packaging=pom` 和 `modules` 聚合项目。这两个 POM 分别负责依赖继承和一次构建多个模块。
3. 写 [ContentApplication](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/ContentApplication.java) 及 [HealthController](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/api/HealthController.java)，练习从需求写到接口。先定下调用人、输入、输出和验收条件，再写 Controller 与后续的 Service、Mapper。健康检查的处理结果固定为 `UP`，数据源连接在第 2 课验收。
4. 从根目录运行 `mvn -s .mvn/settings.xml package`，确认 Reactor 各模块显示 `SUCCESS`，并看到各服务 `target/` 下的可执行 Jar。用 `git status --short` 确认源码和 POM 的变更，生成的 `target/` 由 Git 忽略。

### 第 2 课 · MySQL 与 MyBatis-Plus

MySQL 使用 InnoDB。写课程基本信息和营销信息时需要事务，课程记录按机构查询时需要关注索引。打开 [课程库 SQL](infra/mysql/sql/xc_content.sql) 对照表主键、机构字段和关联字段搞清楚表之间如何连接。父工程的 [POM](xuecheng-plus-parent/pom.xml) 管理 MyBatis-Plus 和 MySQL Connector/J 的版本。

```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
</dependency>
```

#### 初始化数据库

首次在空的本机环境中创建 `.env.mysql`。已有此文件时沿用其中的密码和 JWT 签名密钥。

```bash
if [ ! -e .env.mysql ]; then
  (
    umask 077
    printf 'XC_MYSQL_ROOT_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'XC_CONTENT_DB_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'XC_AUTH_DB_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'XC_AUTH_JWT_SECRET=%s\n' "$(openssl rand -base64 32)"
  ) > .env.mysql
fi
docker compose --env-file .env.mysql up -d mysql
```

用下面的助手命令从项目根目录执行 SQL。先等待 `xc_mysql -N -e 'SELECT 1'` 返回 `1`。

```bash
xc_mysql() {
  docker compose --env-file .env.mysql exec -T mysql sh -c \
    'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql --user=root "$@"' mysql "$@"
}
```

**仅对空库执行下面的完整导入。** 两份原始 SQL 会先删除同名表。有学习数据时，直接从字典迁移开始。

```bash
xc_mysql -e 'CREATE DATABASE IF NOT EXISTS xc_users CHARACTER SET utf8mb4'
xc_mysql xc_content < infra/mysql/sql/xc_content.sql
xc_mysql xc_users < infra/mysql/sql/xc_users.sql
```

新库和已有库都可执行字典迁移。重复执行会保留已修改的字典值。

```bash
xc_mysql < infra/mysql/sql/xc_content_dictionary.sql
xc_mysql -e 'SELECT code, name FROM xc_content.course_dictionary ORDER BY code'
```

首次为账号服务创建本地数据库用户。下面的命令接收上面生成的十六进制密码。已有账号服务且能正常连接时可跳过创建账号。MySQL 的启库脚本已为内容服务账号分配 `xc_content` 的权限。

```bash
xc_auth_db_password="$(sed -n 's/^XC_AUTH_DB_PASSWORD=//p' .env.mysql)"
case "$xc_auth_db_password" in
  ''|*[!0-9a-f]*) printf '使用上面生成的新环境密码，或沿用已配置的账号服务\n' >&2 ;;
  *)
    {
      printf "CREATE USER IF NOT EXISTS 'xc_auth_app'@'%%' IDENTIFIED BY '%s';\n" "$xc_auth_db_password"
      printf "GRANT SELECT, INSERT ON xc_users.xc_user TO 'xc_auth_app'@'%%';\n"
      printf "GRANT SELECT, INSERT ON xc_users.xc_user_role TO 'xc_auth_app'@'%%';\n"
      printf "GRANT SELECT ON xc_users.xc_role TO 'xc_auth_app'@'%%';\n"
      printf "GRANT SELECT ON xc_users.xc_company_user TO 'xc_auth_app'@'%%';\n"
    } | xc_mysql
    ;;
esac
unset xc_auth_db_password
```

依照 [启动服务](#启动服务) 启动内容和账号服务，分别检查 `/content/actuator/health`、`/auth/actuator/health`，预期 `components.db.status` 为 `UP`。跟写时先从 SQL 整理 Java 字段，再写 `@TableName`、主键注解和 `BaseMapper<T>`。第 6 课用课程查询练习从库表到 Entity，再从 Entity 转成响应 VO。

### 第 3 课 · Nacos、Gateway 与前后端联调

1. 启动 `docker compose --env-file .env.mysql up -d nacos portal`。从 [Nacos 服务列表](http://127.0.0.1:8848/nacos/) 检查 `content-api` 和 `auth-api` 注册成功，随后启动网关。服务发现解决「网关去哪里找内容服务」，配置中心解决「内容服务从哪里读配置」。
2. 对照 [Gateway 路由](xuecheng-plus-gateway/src/main/resources/application.yml) 写 `Path=/content/**` 与 `uri=lb://content-api`。分别请求内容服务直连的 `http://127.0.0.1:63040/content/actuator/health`、经网关的 `http://127.0.0.1:63010/content/actuator/health`、经门户的 `http://127.0.0.1:8602/api/content/actuator/health`。结果都应为 `UP`。
3. 管理端的开发代理和门户的 Nginx 都从浏览器同源的 `/api` 转发。Vue 开发服务器可以做开发代理，Nginx 可以做部署代理，需要浏览器直接跨域请求时由 Gateway 配置来源白名单。前端按 [前端](#前端) 启动，验收时查看浏览器网络面板的状态码和响应。

#### 实验一 · 配置来源的优先级

在 [bootstrap.yml](xuecheng-plus-content/xuecheng-plus-content-api/src/main/resources/bootstrap.yml) 读取共享、扩展和按服务名加载的配置。向本机专用实验分组发布三个配置，同一个键分别设置不同值。下面的值会出现在 Actuator 的 `info` 中。

```bash
for entry in xc-lessons-shared:shared xc-content-extension:extension content-api:application; do
  config_id="${entry%:*}.yaml"
  config_source="${entry#*:}"
  config_body="$(printf 'info:\n  course:\n    config-source: %s\n' "$config_source")"
  curl -fsS http://127.0.0.1:8848/nacos/v1/cs/configs \
    --data-urlencode "dataId=$config_id" \
    --data-urlencode 'group=XC_COURSE_LAB' \
    --data-urlencode 'type=yaml' \
    --data-urlencode "content=$config_body"
  printf '\n'
done
```

在启动内容服务的终端加上 `export XC_NACOS_CONFIG_ENABLED=true` 再重启。执行 `curl -fsS http://127.0.0.1:63040/content/actuator/info | jq -r .course.config-source`，先看到 `application`。在 Nacos 的 `XC_COURSE_LAB` 分组删除 `content-api.yaml` 并重启，预期看到 `extension`。再删除 `xc-content-extension.yaml` 并重启，预期看到 `shared`。关闭开关并重启后，匹配本地的 `local-file`。 [Spring Cloud Alibaba 2.2.x 配置说明](https://sca.aliyun.com/en/docs/2.2.x/user-guide/nacos/advanced-guide/)

#### 实验二 · 跨域预检

给网关启动命令追加 `--spring.profiles.active=cors-lab`，它会加载 [本地 CORS 练习配置](xuecheng-plus-gateway/src/main/resources/application-cors-lab.yml)。请求配置中的来源，预期响应头包含对应的 `Access-Control-Allow-Origin`。换一个未配置的来源，预期返回 `403` 或无允许来源头。实验结束后恢复常规网关启动方式。

```bash
curl -i -X OPTIONS http://127.0.0.1:63010/system/dictionary/all \
  -H 'Origin: http://127.0.0.1:8601' \
  -H 'Access-Control-Request-Method: GET' \
  -H 'Access-Control-Request-Headers: Authorization'
```

### 第 4 课 · 学生注册

账号服务使用 `xc_auth_app` 访问 `xc_users`。此账号在 `xc_user` 和 `xc_user_role` 上需要 `SELECT, INSERT`，在 `xc_role` 上需要 `SELECT`。启动时将本机 `.env.mysql` 中的 `XC_AUTH_DB_PASSWORD` 注入进程环境。

账号模块采用 Service 接口和实现类分层。原课的 [AuthService](https://github.com/Cyborg2077/xuecheng-plus/blob/7563d7b1114e284b106b9ebff2a78c4d64a94b58/xuecheng-plus-auth/src/main/java/com/xuecheng/ucenter/service/AuthService.java) 和 [PasswordAuthServiceImpl](https://github.com/Cyborg2077/xuecheng-plus/blob/7563d7b1114e284b106b9ebff2a78c4d64a94b58/xuecheng-plus-auth/src/main/java/com/xuecheng/ucenter/service/impl/PasswordAuthServiceImpl.java) 用同样的方式组织认证逻辑。这里沿用它的命名约定，Spring 也支持直接把具体类注册为 Service。

```text
com.xuecheng.auth
├── api/RegistrationController.java
├── config/PasswordEncoderConfig.java
├── dto/RegistrationRequest.java
├── entity/
├── mapper/
└── service/
    ├── RegistrationService.java
    ├── impl/RegistrationServiceImpl.java
    └── local/LocalVerificationCodeService.java
```

1. **映射表并注册 Mapper。** [XcUser](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/entity/XcUser.java)、[XcRole](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/entity/XcRole.java) 和 [XcUserRole](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/entity/XcUserRole.java) 用 `@TableName` 映射表名，用 `@TableId(type = IdType.INPUT)` 指定应用生成主键。对应 Mapper 继承 `BaseMapper`，由 [AuthApplication](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/AuthApplication.java) 的 `@MapperScan` 注册。
2. **定义表单和 Service 接口。** [RegistrationRequest](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/dto/RegistrationRequest.java) 用 Bean Validation 检查表单字段，用 `@JsonProperty` 保持现有门户字段兼容。随后在 [RegistrationService](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/service/RegistrationService.java) 声明 `createStudent(RegistrationRequest request)`。Controller 通过构造器注入这个接口。
3. **编写 Service 实现。** [RegistrationServiceImpl](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/service/impl/RegistrationServiceImpl.java) 实现业务校验、验证码占用和入库。事务提交后消费验证码，确认回滚后释放仍有效的验证码供重试。在公开的 `@Transactional` 方法中查询启用的 `student` 角色，并调用 `userMapper.insert(user)` 和 `userRoleMapper.insert(userRole)`。密码由 [PasswordEncoderConfig](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/config/PasswordEncoderConfig.java) 提供的 BCrypt 编码器处理。重复账号返回 HTTP 409，角色写入失败会回滚用户记录。
4. **接上门户接口。** [RegistrationController](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/api/RegistrationController.java) 负责请求绑定、字段校验和响应。门户的 `POST /api/checkcode/phone` 经网关转到 `/auth/checkcode/phone`，`POST /api/auth/register` 经 `/auth/**` 路由到注册方法。两条规则见 [Gateway 路由](xuecheng-plus-gateway/src/main/resources/application.yml)。
5. **启用本地验证码并验收。** 使用 `local` profile 启动账号服务，打开 [学生注册页](http://127.0.0.1:8602/register.html)，输入练习手机号 `19900000001`。从账号服务终端取六位码，用新账号提交，预期 HTTP 201。[LocalVerificationCodeService](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/service/local/LocalVerificationCodeService.java) 保证验证码单次有效，且同一手机号在签发后的 30 秒内再次申请会收到 HTTP 429。测试重复账号时，使用有效验证码重复提交已存在的账号。收到 HTTP 409 后，可以在验证码有效期内改正账号并重新提交。

在 `xc_users` 中查询刚注册的账号。将 `phase4_demo` 换成你在页面填写的账号。预期得到一行 `student`，密码哈希长度为 `60`。

```sql
SELECT u.username, u.utype, r.role_code,
       CHAR_LENGTH(u.password) AS hash_length
FROM xc_user u
JOIN xc_user_role ur ON ur.user_id = u.id
JOIN xc_role r ON r.id = ur.role_id
WHERE u.username = 'phase4_demo';
```

### 第 5 课 · 学生登录

先用第 4 课注册自己的学生账号。第五课复用 `entity/XcUser.java`、`mapper/XcUserMapper.java` 和 `config/PasswordEncoderConfig.java`。先确认 MySQL、Nacos 和门户已启动，账号服务的健康检查通过。完成登录接口后，再用同一个账号验收。

| 请求 | 验收结果 |
| --- | --- |
| `POST /api/auth/login` | 正确账号密码时返回 HTTP 200 和 `access_token` |
| `POST /api/auth/login` | 账号不存在或密码错误时返回 HTTP 401 和 `errMessage` |
| `POST /api/auth/login` | 必填字段为空时返回 HTTP 400 和 `errMessage` |
| `GET /api/auth/me` | 带有效 Bearer 令牌时返回 `userid`、`username`、`name`，缺少令牌或签名无效时返回 HTTP 401 |

两个请求经门户去掉 `/api` 前缀，再走 Gateway 的 `/auth/**` 路由。所有 Java 路径都相对 `xuecheng-plus-auth/src/main/java/com/xuecheng/auth/`。按下表的顺序创建文件，每个文件的完整代码都在对应步骤中。

| 步骤 | 创建顺序 | 依赖 |
| --- | --- | --- |
| 1 | 修改账号模块 `pom.xml`，生成本地 JWT 密钥 | 第 4 课项目和 `.env.mysql` |
| 2 | `dto/LoginRequest.java` → `service/LoginService.java` | Web 和表单校验依赖 |
| 3 | 阅读 Spring Security 的 `UserDetailsService` → `security/StudentPrincipal.java` → `service/impl/StudentUserDetailsServiceImpl.java` | 第 1 步的 Starter、第 4 课的 `XcUserMapper` |
| 4 | `config/JwtConfig.java` | 第 1 步的 Starter 和签名密钥 |
| 5 | `config/AuthSecurityConfig.java` | 第 3 步的账号加载器、第 4 步的 `JwtDecoder`、注册用的 `PasswordEncoder` |
| 6 | `service/impl/LoginServiceImpl.java` | 第 2 步的 `LoginService`、第 3 步的 `StudentPrincipal`、第 4 步的密钥、第 5 步的 `AuthenticationManager` |
| 7 | `vo/LoginTokenVO.java`、`vo/StudentProfileVO.java`、`vo/ErrorVO.java` | 门户已使用的 JSON 字段 |
| 8 | `api/LoginController.java` | 第 2 步的 `LoginService` 接口、第 6 步的实现 Bean、第 7 步的 VO |
| 9 | 打包并验收 | 账号服务、Nacos、Gateway 和门户 |

#### 1. 添加依赖和签名密钥

确认 `xuecheng-plus-auth/pom.xml` 的 `<dependencies>` 中有以下 Starter。如果 POM 中已经有这一条，重新加载 Maven 即可。

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

Spring Boot 2.3.7 通过这个 Starter 引入 `spring-security-core`。第 3 步用到的 `UserDetailsService` 和 `AuthorityUtils` 都来自这个依赖。 [Starter 依赖定义](https://raw.githubusercontent.com/spring-projects/spring-boot/v2.3.7.RELEASE/spring-boot-project/spring-boot-starters/spring-boot-starter-oauth2-resource-server/build.gradle)

从项目根目录运行以下命令，为本地练习生成 32 字节的签名密钥。后续启动账号服务时继续读取同一个值。

```bash
if ! rg -q '^XC_AUTH_JWT_SECRET=' .env.mysql; then
  chmod 600 .env.mysql
  printf 'XC_AUTH_JWT_SECRET=%s\n' "$(openssl rand -base64 32)" >> .env.mysql
fi
```

#### 2. 定义 DTO 和 Service 接口

先创建 `LoginRequest` 接收 JSON 表单，再创建 `LoginService` 声明登录操作。第 6 步会实现该接口。`login` 返回签好的 JWT，第 8 步的 Controller 会用第 7 步定义的 `LoginTokenVO` 返回它。

##### `dto/LoginRequest.java`

```java
package com.xuecheng.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class LoginRequest {

    @NotBlank(message = "请输入账号")
    @Size(max = 45, message = "账号最多45个字符")
    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "请输入密码")
    @Size(max = 72, message = "密码最多72个字符")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
```

##### `service/LoginService.java`

```java
package com.xuecheng.auth.service;

import com.xuecheng.auth.dto.LoginRequest;

public interface LoginService {

    String login(LoginRequest request);
}
```

#### 3. 先看框架接口，再实现学生账号查询

`LoginService` 是项目自己的业务接口。这里的账号查询实现使用 Spring Security 已经定义好的 `org.springframework.security.core.userdetails.UserDetailsService`，它声明 `UserDetails loadUserByUsername(String username)`。在 IDE 中跳转到接口定义后，直接实现这一个方法即可。 [Spring Security 5.3.6 接口源码](https://raw.githubusercontent.com/spring-projects/spring-security/5.3.6.RELEASE/core/src/main/java/org/springframework/security/core/userdetails/UserDetailsService.java)

先创建 `StudentPrincipal` 保存认证需要的用户名、密码哈希和权限，以及签发 JWT 需要的学生 ID 和昵称。再创建查询实现，用 MyBatis-Plus 查出学生并构造 `StudentPrincipal`。

##### `security/StudentPrincipal.java`

```java
package com.xuecheng.auth.security;

import com.xuecheng.auth.entity.XcUser;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.util.StringUtils;

public class StudentPrincipal extends User {

    private final String userId;
    private final String displayName;

    public StudentPrincipal(XcUser account) {
        super(account.getUsername(), account.getPassword(),
                AuthorityUtils.createAuthorityList("ROLE_STUDENT"));
        this.userId = account.getId();
        this.displayName = StringUtils.hasText(account.getNickname())
                ? account.getNickname() : account.getUsername();
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }
}
```

`StudentPrincipal` 是认证过程里的用户对象。`AuthorityUtils` 在这里把 `ROLE_STUDENT` 包装成 Spring Security 能读取的权限列表。第 8 步的 `/me` 用 `StudentProfileVO` 返回门户需要的三个字段。

##### `service/impl/StudentUserDetailsServiceImpl.java`

如果已经按旧版建了空的 `StudentUserDetailsService.java`，在 IDE 中将类和文件一起重命名为 `StudentUserDetailsServiceImpl`，然后填入下面的实现。

```java
package com.xuecheng.auth.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.auth.entity.XcUser;
import com.xuecheng.auth.mapper.XcUserMapper;
import com.xuecheng.auth.security.StudentPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class StudentUserDetailsServiceImpl implements UserDetailsService {

    private static final String STUDENT_TYPE = "101001";
    private static final String ACTIVE_STATUS = "1";

    private final XcUserMapper users;

    public StudentUserDetailsServiceImpl(XcUserMapper users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        XcUser account = users.selectOne(Wrappers.<XcUser>lambdaQuery()
            .select(XcUser::getId, XcUser::getUsername, XcUser::getPassword, XcUser::getNickname)
            .eq(XcUser::getUsername, username)
            .eq(XcUser::getUtype, STUDENT_TYPE)
            .eq(XcUser::getStatus, ACTIVE_STATUS));
        if (account == null || !StringUtils.hasText(account.getPassword())) {
            throw new UsernameNotFoundException("账号或密码错误");
        }
        return new StudentPrincipal(account);
    }
}
```

查询条件是用户名、学生类型 `101001` 和启用状态 `1`。查不到可用账号时抛出 `UsernameNotFoundException`，密码比对由第 5 步配置的 `DaoAuthenticationProvider` 处理。

**第一个检查点。** 用 JDK 8 从根目录编译账号模块，看到 `BUILD SUCCESS` 后再继续。第 4 至第 8 步也可以用同一条命令检查代码。第 9 步再重新启动服务并打通请求。

```bash
mvn -s .mvn/settings.xml -pl xuecheng-plus-auth -am compile
```

#### 4. 先准备 JWT 密钥与验签 Bean

`JwtConfig` 暴露两个 Bean。`SecretKey` 会在第 6 步用于 HS256 签名。`JwtDecoder` 会在第 5 步接到过滤链上，检查 Bearer 令牌的签名、时间、签发方和受众。两个 Bean 使用第 1 步的同一把密钥。 [Spring Security JWT 验签](https://docs.spring.io/spring-security/site/docs/5.3.6.RELEASE/reference/html5/)

##### `config/JwtConfig.java`

```java
package com.xuecheng.auth.config;

import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.Assert;

@Configuration
public class JwtConfig {

    public static final String ISSUER = "xuecheng-auth";
    public static final String AUDIENCE = "xuecheng-portal";

    @Bean
    public SecretKey portalJwtKey(@Value("${XC_AUTH_JWT_SECRET}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
        Assert.isTrue(bytes.length >= 32, "JWT 签名密钥至少需要 32 字节");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey portalJwtKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(portalJwtKey).build();
        OAuth2TokenValidator<Jwt> portalToken = jwt -> {
            if (jwt.getExpiresAt() != null && jwt.getAudience() != null
                    && jwt.getAudience().contains(AUDIENCE)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(Arrays.asList(
            JwtValidators.createDefaultWithIssuer(ISSUER), portalToken
        )));
        return decoder;
    }
}
```

#### 5. 接入密码认证和 JWT 过滤链

把第 3 步的 `UserDetailsService` 和第 4 课的 BCrypt `PasswordEncoder` 交给 `DaoAuthenticationProvider`。认证时它先查学生，再比较用户提交的密码与数据库里的哈希。配置通过接口类型注入账号查询实现。

HTTP 规则放行登录、注册、验证码和健康检查，其余请求必须带有效令牌。账号服务的 `context-path` 是 `/auth`，因此这里的匹配规则使用 `/login` 和 `/register`。`oauth2ResourceServer().jwt()` 会使用第 4 步注册好的 `JwtDecoder`。 [Spring Security 账号密码认证](https://docs.spring.io/spring-security/site/docs/5.3.6.RELEASE/reference/html5/#servlet-authentication-daoauthenticationprovider)

##### `config/AuthSecurityConfig.java`

```java
package com.xuecheng.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class AuthSecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public AuthenticationManager loginAuthenticationManager(
            UserDetailsService users, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(users);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/error").permitAll()
                .antMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**").permitAll()
                .antMatchers(HttpMethod.POST, "/login", "/register", "/checkcode/phone").permitAll()
                .anyRequest().authenticated()
            .and()
            .oauth2ResourceServer().jwt();
    }
}
```

#### 6. 实现登录业务并签发令牌

`LoginServiceImpl` 实现第 2 步的 `LoginService`，通过 `AuthenticationManager` 完成账号密码认证。认证通过后，取出 `StudentPrincipal`，用用户 ID 作为 JWT 的主体，并附上门户要展示的用户名和昵称。令牌有效期设为 30 分钟。

##### `service/impl/LoginServiceImpl.java`

```java
package com.xuecheng.auth.service.impl;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.xuecheng.auth.config.JwtConfig;
import com.xuecheng.auth.dto.LoginRequest;
import com.xuecheng.auth.security.StudentPrincipal;
import com.xuecheng.auth.service.LoginService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginServiceImpl implements LoginService {

    private static final int TOKEN_SECONDS = 1800;
    private static final int BCRYPT_MAX_BYTES = 72;

    private final AuthenticationManager authenticationManager;
    private final SecretKey portalJwtKey;

    public LoginServiceImpl(AuthenticationManager authenticationManager, SecretKey portalJwtKey) {
        this.authenticationManager = authenticationManager;
        this.portalJwtKey = portalJwtKey;
    }

    @Override
    public String login(LoginRequest request) {
        String password = request.getPassword();
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername().trim(), password)
            );
        } catch (AuthenticationException error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误", error);
        }

        StudentPrincipal student = (StudentPrincipal) authentication.getPrincipal();
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(student.getUserId())
                .issuer(JwtConfig.ISSUER)
                .audience(JwtConfig.AUDIENCE)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(TOKEN_SECONDS)))
                .claim("preferred_username", student.getUsername())
                .claim("name", student.getDisplayName())
                .build();

        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(portalJwtKey.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException error) {
            throw new IllegalStateException("签发登录令牌失败", error);
        }
    }
}
```

#### 7. 定义接口返回的 VO

本课用 `LoginRequest`（DTO）接收表单，用 `XcUser`（Entity）映射数据库记录，用 `vo` 包里的类定义接口响应。VO 在这里指 View Object。三个 VO 都通过构造器接收数据，Spring MVC 用 Jackson 将它们序列化成 JSON。

| 返回类 | 使用位置 | JSON 字段 |
| --- | --- | --- |
| `LoginTokenVO` | 登录成功 | `access_token` |
| `StudentProfileVO` | 查询当前学生成功 | `userid`、`username`、`name` |
| `ErrorVO` | 登录失败或表单校验失败 | `errMessage` |

##### `vo/LoginTokenVO.java`

```java
package com.xuecheng.auth.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginTokenVO {

    private final String accessToken;

    public LoginTokenVO(String accessToken) {
        this.accessToken = accessToken;
    }

    @JsonProperty("access_token")
    public String getAccessToken() {
        return accessToken;
    }
}
```

##### `vo/StudentProfileVO.java`

```java
package com.xuecheng.auth.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StudentProfileVO {

    private final String userId;
    private final String username;
    private final String name;

    public StudentProfileVO(String userId, String username, String name) {
        this.userId = userId;
        this.username = username;
        this.name = name;
    }

    @JsonProperty("userid")
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }
}
```

##### `vo/ErrorVO.java`

```java
package com.xuecheng.auth.vo;

public class ErrorVO {

    private final String errMessage;

    public ErrorVO(String errMessage) {
        this.errMessage = errMessage;
    }

    public String getErrMessage() {
        return errMessage;
    }
}
```

`@JsonProperty` 让 Java 使用驼峰命名，同时保留门户读取的 `access_token` 和 `userid`。`ErrorVO` 只定义错误消息字段，HTTP 状态码由 Controller 的异常处理方法设置。

#### 8. 编写登录和查询当前用户接口

`POST /login` 把校验通过的表单交给 `LoginService`，再把签好的 JWT 装进 `LoginTokenVO`。`GET /me` 从已经验签的 `Jwt` 取出用户 ID、用户名和昵称，构造 `StudentProfileVO`。登录失败和表单校验失败统一用 `ErrorVO` 返回错误消息。

##### `api/LoginController.java`

```java
package com.xuecheng.auth.api;

import com.xuecheng.auth.dto.LoginRequest;
import com.xuecheng.auth.service.LoginService;
import com.xuecheng.auth.vo.ErrorVO;
import com.xuecheng.auth.vo.LoginTokenVO;
import com.xuecheng.auth.vo.StudentProfileVO;
import javax.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LoginController {

    private final LoginService logins;

    public LoginController(LoginService logins) {
        this.logins = logins;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginTokenVO> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LoginTokenVO(logins.login(request)));
    }

    @GetMapping("/me")
    public StudentProfileVO me(@AuthenticationPrincipal Jwt jwt) {
        return new StudentProfileVO(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("name"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVO> loginError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatus())
                .body(new ErrorVO(error.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO invalidRequest(MethodArgumentNotValidException error) {
        FieldError fieldError = error.getBindingResult().getFieldError();
        String message = fieldError == null ? "登录资料有误" : fieldError.getDefaultMessage();
        return new ErrorVO(message);
    }
}
```

#### 9. 打包并验收登录、刷新和退出

在根目录使用 JDK 8 执行 `mvn -s .mvn/settings.xml package`，再按 [启动服务](#启动服务) 的命令重启账号服务，让它读到 `XC_AUTH_JWT_SECRET`。先检查账号服务直连健康状态，再检查 Nginx 和网关的转发。两个响应的 `components.db.status` 都应为 `UP`。

```bash
curl -fsS http://127.0.0.1:63070/auth/actuator/health
curl -fsS http://127.0.0.1:8602/api/auth/actuator/health
```

打开[门户登录页](http://127.0.0.1:8602/sign.html)，在浏览器网络面板确认以下请求。

1. 输入刚注册的账号，故意输错一次密码。页面应提示「账号或密码错误」，网络面板显示 HTTP 401，响应 JSON 为 `{"errMessage":"账号或密码错误"}`。
2. 输入正确密码。登录接口应返回 HTTP 200，响应 JSON 的字段名为 `access_token`。门户跳回首页，页头显示学生昵称。刷新后，`GET /api/auth/me` 应返回 HTTP 200，响应 JSON 的字段为 `userid`、`username`、`name`。
3. 点击页头「退出」并确认。当前标签页的令牌会被清除。用下方命令验证缺少令牌或收到无效令牌时，接口均返回 HTTP 401。

```bash
curl -i http://127.0.0.1:8602/api/auth/me
curl -i -H 'Authorization: Bearer invalid-token' http://127.0.0.1:8602/api/auth/me
```

门户发送登录请求时把账号和密码放在 JSON 请求体中。获取的令牌存放在当前标签页，通过同源请求的 `Authorization` 头发送。退出清除浏览器中的令牌，服务端按签发时设置的 30 分钟有效期验签。

### 第 6 课 · 机构课程分页查询

从管理端的课程列表开始。课程名称支持模糊查询，审核状态和发布状态支持精确筛选。管理端通过网关从 `xc_content.course_base` 读取当前练习机构的课程。后续再用同一张表衔接新增、编辑和发布。 [原项目的内容管理笔记](https://cyborg2077.github.io/2023/02/02/XuechengOnlinePart2/)

#### 复用现有环境和入口

- 后端在 `xuecheng-plus-content/xuecheng-plus-content-api` 中继续写。现有模块已引入 MyBatis-Plus，账号 `xc_content_app` 连接 `xc_content`。数据库结构和示例数据见 [`xc_content.sql`](infra/mysql/sql/xc_content.sql)。
- 管理端通过 [`courses.ts`](web/admin/src/api/courses.ts) 请求 `POST /api/content/course/list`。Vue 开发代理去掉 `/api`，Gateway 将 `/content/**` 转发给 `content-api`，服务内的 Controller 映射为 `POST /course/list`。
- 数据库查询按 `company_id` 限定范围。当前版本按第 8 课的方式从机构令牌读取机构 ID，示例机构为 `1232141425`。

按[启动服务](#启动服务)和[前端](#前端)启动内容服务、网关和管理端后，可以通过管理端代理预检数据源。响应的 `components.db.status` 应为 `UP`。

```bash
curl -fsS http://127.0.0.1:8601/api/content/actuator/health
```

在学习库中可用以下只读语句核对示例数据。

```sql
SELECT company_id, COUNT(*) AS course_count
FROM course_base
GROUP BY company_id
ORDER BY company_id;

SELECT id, name, audit_status, status, create_date
FROM course_base
WHERE company_id = 1232141425 AND name LIKE '%java%'
ORDER BY id DESC;
```

#### 接口约定

| 位置 | 字段 | 规则 |
| --- | --- | --- |
| URL 查询参数 | `pageNo`、`pageSize` | 缺省为 `1`、`10`。页码从 `1` 开始，每页 `1` 至 `100` 条 |
| JSON 请求体 | `courseName`、`auditStatus`、`publishStatus` | 条件可省略。分别查询 `name`、`audit_status`、`status` |
| JSON 响应 | `items`、`counts`、`page`、`pageSize` | 每页按 `id` 降序。`counts` 是符合条件的总条数 |
| `items` 中的课程 | `id`、`name`、`createDate`、`auditStatus`、`status`、`teachmode` | `CourseListItemVO` 提供管理端展示需要的字段 |

第一条联调用例可以发送 `POST /api/content/course/list?pageNo=1&pageSize=2`，请求体为 `{"courseName":"java"}`。预期 `items` 最多两条，`counts` 是该机构所有匹配课程的数量。任务数和收费信息在后续关联教学计划、营销信息时补齐。

#### 跟写顺序

| 步骤 | 完成内容 |
| --- | --- |
| 1 | 从 `course_base` 建立 `CourseBase` Entity 和 `CourseBaseMapper`，在现有 `ContentApplication` 注册 Mapper 扫描 |
| 2 | 配置 MyBatis-Plus 的 `PaginationInnerInterceptor`，验证分页和总数查询 |
| 3 | 定义分页参数、筛选 DTO、`CourseListItemVO` 和分页返回 VO |
| 4 | 先写 `CourseQueryService` 接口，再写 `CourseQueryServiceImpl`，完成机构限定、筛选、分页和 VO 转换 |
| 5 | 写 `CourseQueryController`，绑定 URL 参数与 JSON 请求体，校验分页参数 |
| 6 | 打包并启动后端，直连内容服务、经过 Gateway 验证接口 |
| 7 | 接入管理端课程列表，验证筛选、翻页及空结果 |

先从第 8 课的登录接口获取 `ORG_TOKEN`。用下面的命令验证第 1 页和第 2 页，预期数据按 `id` 降序且两页之间没有重复。筛选无匹配时返回 `200`、`items: []` 和 `counts: 0`。非法分页参数返回 `400`。

```bash
for page_no in 1 2; do
  curl -fsS "http://127.0.0.1:63010/content/course/list?pageNo=$page_no&pageSize=2" \
    -H "Authorization: Bearer $ORG_TOKEN" \
    -H 'Content-Type: application/json' -d '{"courseName":"java"}'
done
```

打开[机构课程管理页](http://127.0.0.1:8601/#/organization/course-list)验证名称、审核状态、发布状态筛选和翻页。筛选条件或每页条数变化时会回到第 1 页。课程列表优先从数据字典读取审核状态、发布状态和课程模式，服务暂不可用时可使用页面内的选项。

#### 接口文档、数据字典与统一异常

1. **先写接口契约。** 以「机构管理员分页筛选课程」为需求，先确定 URL 分页参数、JSON 筛选条件和响应字段，再写请求 DTO 与响应 VO。内容服务启动前设置 `export XC_OPENAPI_ENABLED=true`，打开 [Swagger UI](http://127.0.0.1:63040/content/swagger-ui/index.html) 查看 `POST /course/list`。点击 Authorize，填入第 8 课取得的机构令牌，然后执行查询。OpenAPI JSON 可从 `/content/v3/api-docs` 获取。 [Springdoc OpenAPI v1](https://springdoc.org/v1/)
2. **把状态编码放到数据库。** 按 [字典迁移](infra/mysql/sql/xc_content_dictionary.sql) 建表和录入数据，用 Entity 对应字段，使用 MyBatis-Plus Mapper，先定义 `CourseDictionaryService` 接口，再写实现，最后写 Controller。请求 `GET http://127.0.0.1:63010/system/dictionary/all`。查询结果中 `202` 是审核状态组，`202002` 是其中的「未提交」。Vue 管理端读取相同的接口。
3. **把接口错误做成一致的响应。** 在 Controller 的入参上使用 `@Valid`。把各个 Controller 重复的异常 handler 收口到 [ContentErrorHandler](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/api/ContentErrorHandler.java)。用合法机构令牌请求分页时，`pageNo=0` 和不合法的 JSON 都应返回 HTTP 400 与 `errMessage`。第 7–9 课继续验收业务异常，跨机构课程返回 404，状态冲突返回 409。

### 第 7 课 · 课程分类与新增课程

沿用第 6 课的内容服务、Gateway、管理端和 `local` profile。课程列表的「添加课程」入口连接下面两个接口。

| 管理端接口 | 成功响应 |
| --- | --- |
| `GET /api/content/course-category/tree-nodes` | `200`，返回可选的两级分类。末级节点的 `childrenTreeNodes` 为 `null`，让管理端级联选择器识别为可选的叶子节点 |
| `POST /api/content/course` | `201`，直接返回 `id`、`name`、`auditStatus`、`status` |

[CourseCreateController](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/api/CourseCreateController.java) 负责校验请求、读取登录机构并返回 VO。[CourseCreateServiceImpl](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/service/impl/CourseCreateServiceImpl.java) 校验分类父子关系和收费价格，并在一个事务内写入 `course_base` 和 `course_market`。营销记录的 `id` 使用基本信息表生成的课程 ID。新课程的审核状态为 `202002`，发布状态为 `203001`。

在课程列表点击「添加课程」，选择录播或直播，填写基本信息后点击「保存课程」。预期看到保存成功提示，页面回到列表，并能按名称查到新课程。课程封面可选填地址，文件上传将在媒资课接入。

也可以直接向内容服务提交一个免费课程，再用返回的 `id` 检查两张表。

```bash
curl -i http://127.0.0.1:63040/content/course \
  -H "Authorization: Bearer $ORG_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"第七课新增验收","users":"编程初学者","mt":"1-1","st":"1-1-2","grade":"204001","teachmode":"200002","charge":"201000"}'
```

```sql
SELECT b.id, b.company_id, b.name, b.audit_status, b.status, m.charge, m.price
FROM course_base b
JOIN course_market m ON m.id = b.id
WHERE b.name = '第七课新增验收'
ORDER BY b.id DESC;
```

将 `st` 改成不属于 `mt` 的 `1-2-1`，或给收费课程传 `price: 0`，应返回 `400` 和 `errMessage`。任何一张表写入失败时，新增事务都会回滚。

### 第 8 课 · 机构权限与课程编辑

机构管理员通过 `POST /api/auth/organization/login` 登录。账号服务检查启用的 `teachmanager` 角色和 `xc_company_user` 关联，再签发受众为 `xuecheng-admin`、权限为 `course:manage` 的令牌。内容服务通过 `ContentSecurityConfig` 验签，按令牌中的 `company_id` 限定课程归属。

首次接入时，由数据库管理员执行下面的授权。本机账号服务只需读取机构关联。

```sql
GRANT SELECT ON xc_users.xc_company_user TO 'xc_auth_app'@'%';
```

如果是刚初始化的本地库，可以创建一个自己的机构练习账号。先在终端运行 `htpasswd -nBC 10 lesson8_org` 并输入练习密码，复制输出中冒号后面的 BCrypt 哈希。把下面的 SQL 保存到临时文件，用 `xc_mysql xc_users < 文件路径` 导入。将占位内容换成你的完整哈希。样例机构 `1232141425` 已包含在第 2 课的数据库中。

```sql
START TRANSACTION;
SET @user_id = REPLACE(UUID(), '-', '');

INSERT INTO xc_user (id, username, password, name, utype, status, create_time)
VALUES (@user_id, 'lesson8_org', '这里粘贴 BCrypt 哈希', '机构练习账号', '101002', '1', NOW());

INSERT INTO xc_user_role (id, user_id, role_id, create_time)
SELECT REPLACE(UUID(), '-', ''), @user_id, id, NOW()
FROM xc_role
WHERE role_code = 'teachmanager' AND status = '1';

INSERT INTO xc_company_user (id, company_id, user_id)
VALUES (REPLACE(UUID(), '-', ''), '1232141425', @user_id);
COMMIT;
```

浏览器可从[机构登录页](http://127.0.0.1:8601/#/login?isRegnew=0)登录。接口验收可在终端输入机构账号密码，获取后续课程使用的 `ORG_TOKEN`。

```bash
printf '机构账号：'; IFS= read -r org_username
printf '机构密码：'; IFS= read -rs org_password; printf '\n'
ORG_TOKEN="$(jq -nc --arg username "$org_username" --arg password "$org_password" \
  '{username: $username, password: $password}' | \
  curl -fsS http://127.0.0.1:63010/auth/organization/login \
    -H 'Content-Type: application/json' --data-binary @- | jq -er '.access_token')"
unset org_password
```

`GET /api/content/course/{id}` 用于回显基本信息和营销信息。`PUT /api/content/course` 在同一事务更新这两张表。跨机构读取和编辑返回 `404`，已发布或审核中的课程拒绝编辑。

#### 权限、组织归属和验收

沿着 `xc_user → xc_user_role → xc_role` 查询账号角色，再查 `xc_company_user` 确认机构归属。读 [机构登录实现](xuecheng-plus-auth/src/main/java/com/xuecheng/auth/service/impl/OrganizationLoginServiceImpl.java)，看角色检查后如何把 `course:manage` 和 `company_id` 放进 JWT，再看 [内容服务验签与授权](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/config/ContentSecurityConfig.java)。角色决定可以做哪些操作，机构归属决定可以操作哪些记录。用普通学生令牌调用管理接口，预期认证失败。用机构令牌访问其他机构的课程，预期 404。

第 5 课的练习实现了账号密码登录、令牌签发和资源服务验签。复习时用一张时序图把浏览器、网关、认证服务和资源服务连起来，再对照 OAuth2 授权码流程中客户端、授权服务器和资源服务器各自的职责。统一认证入口、独立登录验证码、网关集中验签、微信扫码和细粒度数据库权限属于后续认证专题。微信真实扫码需要可用的微信开放平台应用和回调配置。

### 第 9 课 · 课程大纲与教师配置

在课程列表打开一门本机构草稿课程的「大纲与教师」。[CourseStructureController](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/api/CourseStructureController.java) 读取令牌中的机构 ID，[CourseStructureServiceImpl](xuecheng-plus-content/xuecheng-plus-content-api/src/main/java/com/xuecheng/content/service/impl/CourseStructureServiceImpl.java) 执行归属校验和状态校验。

| 操作 | 内容服务路径 |
| --- | --- |
| 查询课程大纲 | `GET /content/teachplan/{courseId}/tree-nodes` |
| 新增或编辑章、小节 | `POST /content/teachplan` |
| 同级上移或下移 | `POST /content/teachplan/moveup/{id}`、`POST /content/teachplan/movedown/{id}` |
| 删除节点 | `DELETE /content/teachplan/{id}` |
| 查询、保存、删除教师 | `GET /content/courseTeacher/list/{courseId}`、`POST /content/courseTeacher`、`DELETE /content/courseTeacher/course/{courseId}/{teacherId}` |

新增章时 `parentid=0`、`grade=1`。新增小节时 `parentid` 是本课程有效章节的 ID、`grade=2`。读取时按 `parentid` 组树。写操作在事务内先锁课程记录，排序时重算同组的 `orderby`。删除仍有小节的章返回 `409`，已删除的节点以 `status=0` 保留。教师按课程管理，同一课程内的重名返回 `409`。

验收时添加两章和一个小节，保存小节名称、调整章节顺序并刷新确认结果，再新增、编辑、删除一位教师。用另一机构账号访问同一课程的大纲或教师列表应返回 `404`。

### 第 10 课 · 媒资上传与转码

#### 第 1 步 · 从零搭建媒资服务

第 9 课保存了章和小节。接下来要把视频上传到对象存储，把文件名、所属机构和处理状态写进 MySQL。后台任务收到待处理记录后运行 FFmpeg。转码成功后，内容服务才能把对应的媒资绑定到课程小节。

这一步的目标是创建一个独立的 Spring Boot 服务，启动后直接访问健康检查。继续使用第 1 课的父工程和 JDK 8。

**1. 创建 Maven 模块。** 在根目录新建 `xuecheng-plus-media/pom.xml`。模块继承父 POM，Web 依赖提供内置 Tomcat，Actuator 提供健康检查。

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.xuecheng</groupId>
        <artifactId>xuecheng-plus-parent</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../xuecheng-plus-parent/pom.xml</relativePath>
    </parent>

    <artifactId>xuecheng-plus-media</artifactId>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

在根目录的 `pom.xml` 中，把下一行加到现有的 `<modules>` 里面，然后在 IDEA 重新加载 Maven。

```xml
<module>xuecheng-plus-media</module>
```

**2. 编写启动类。** 新建 `xuecheng-plus-media/src/main/java/com/xuecheng/media/MediaApplication.java`。

```java
package com.xuecheng.media;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MediaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MediaApplication.class, args);
    }
}
```

**3. 配置本地端口。** 新建 `xuecheng-plus-media/src/main/resources/application.yml`。使用 `63050` 避免与网关、内容和账号服务冲突。设置了 `context-path` 后，请求以 `/media` 开头。

```yaml
server:
  address: 127.0.0.1
  port: 63050
  servlet:
    context-path: /media

spring:
  application:
    name: media-api
```

**4. 打包和验收。** 在根目录先打包，再启动媒资服务。

```bash
export JAVA_HOME="$(/usr/libexec/java_home -F -v 1.8.0)"
mvn -s .mvn/settings.xml -pl xuecheng-plus-media -am package
"$JAVA_HOME/bin/java" -jar xuecheng-plus-media/target/xuecheng-plus-media-0.0.1-SNAPSHOT.jar
```

另开一个终端检查服务。预期 HTTP 200，响应是 `{"status":"UP"}`。

```bash
curl -i http://127.0.0.1:63050/media/actuator/health
```

完成验收后，第 2 步再配置对象存储，先完成一个文件的上传、读取和内容比对。
