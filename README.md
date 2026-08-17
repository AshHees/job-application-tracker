# 求职投递管理系统

一个自己用的求职投递管理工具：记录投递的公司、岗位、渠道、薪资、状态和面试时间，并用统计和提醒看清整体进度。

## 技术栈

- Java 21
- Spring Boot 4.0.7
- MyBatis
- MySQL 8
- JWT + BCrypt
- 原生 HTML / CSS / JavaScript

## 功能

- 注册 / 登录，密码 BCrypt 加密，登录返回 JWT
- 投递记录：新增、查询、修改、删除
- 按状态筛选、按公司/岗位关键词搜索、分页
- 状态统计：待筛选 / 笔试 / 面试 / Offer / 已挂
- 未来 3 天面试提醒
- 前端页面：登录、注册、统计、投递管理

## 快速启动

1. 安装 JDK 21、MySQL 8，并启动 MySQL
2. 修改 `src/main/resources/application.properties` 里的数据库用户名和密码
3. 用 IDEA 打开项目，运行 `JobApplicationTrackerApplication`
4. 浏览器打开 `http://localhost:8080`

## 数据表

### t_user

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT | 主键自增 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | BCrypt 加密后的密码 |
| created_at | DATETIME | 注册时间 |

### t_application

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT | 主键自增 |
| user_id | BIGINT | 所属用户 |
| company_name | VARCHAR(100) | 公司名称 |
| position | VARCHAR(100) | 岗位 |
| location | VARCHAR(100) | 地点 |
| channel | VARCHAR(50) | 投递渠道 |
| salary | VARCHAR(50) | 薪资范围 |
| status | VARCHAR(20) | 状态 |
| applied_at | DATE | 投递日期 |
| next_interview_time | DATETIME | 面试时间 |
| note | TEXT | 备注 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /register | 注册 |
| POST | /login | 登录，返回 JWT |
| POST | /applications | 新增投递 |
| GET | /applications | 分页查询，支持 status、keyword |
| GET | /applications/{id} | 查询单条 |
| PUT | /applications/{id} | 修改投递 |
| DELETE | /applications/{id} | 删除投递 |
| GET | /applications/stats | 状态统计 |
| GET | /applications/upcoming | 未来 N 天面试提醒 |

除注册和登录外，接口都需要请求头：

```text
Authorization: Bearer <token>
```
