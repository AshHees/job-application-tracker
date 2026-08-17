# 部署说明

## 方式一：本地直接运行 jar

前置条件：JDK 21+、MySQL 8，MySQL 中已建好 `job_tracker` 数据库和表。

```text
mvnw.cmd package
java -jar target/job-application-tracker-0.0.1-SNAPSHOT.jar
```

默认连接本机 MySQL。如果数据库地址或密码不同，运行时通过环境变量覆盖：

```text
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/job_tracker?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=你的数据库密码
JWT_SECRET=请换成一段足够长的随机字符串
```

## 方式二：Docker Compose 一键启动

前置条件：安装 Docker Desktop。

1. 复制环境变量示例文件：

   ```text
   cp .env.example .env
   ```

2. 编辑 `.env`，把数据库密码和 `JWT_SECRET` 改成自己的值。

3. 启动：

   ```text
   docker compose up -d --build
   ```

4. 浏览器打开 `http://localhost:8080`。

说明：

- 第一次启动时，`mysql/init/01-schema.sql` 会自动建表。
- 如果 MySQL 数据卷已经存在，初始化脚本不会再次执行。
- 停止服务用 `docker compose down`，删除数据库数据用 `docker compose down -v`。
