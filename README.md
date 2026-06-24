# 宠物商城大作业项目

## 环境要求

- IntelliJ IDEA 2026.1.2
- JDK 21
- Maven 3.9
- MySQL 8.0
- Tomcat 10.1（可选，项目也可使用 Maven 直接启动）

## 技术栈

- Spring Boot 3.3.6
- Spring MVC
- MyBatis 3
- Thymeleaf
- MySQL 8.0
- Jakarta Servlet / Tomcat 10.1

## 数据库配置

数据库连接配置位于 `src/main/resources/application.properties`：

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/pet_mall?createDatabaseIfNotExist=true...
spring.datasource.username=root
spring.datasource.password=123456
```

项目启动时会执行：

- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`

注意：当前配置 `spring.sql.init.mode=always` 会在每次启动时重建演示数据库，便于课程检查。如需保留业务数据，请改为 `never` 并手动执行 SQL。

## 初始账号

| 类型 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin1` | `admin1` | 管理账号、审批商家、打回商品 |
| 普通用户 | `user1` | `user1` | 浏览商品、购物车、下单、发货前取消 |
| 示例商家 | `seller1` | `seller1` | 已审核通过，可上架商品和发货 |
| 待审商家 | `seller2` | `seller2` | 可登录后台，但不能上架商品 |

## 运行方式

1. 使用 IDEA 打开 `pet-mall` 目录。
2. 确认 IDEA Project SDK 为 JDK 21。
3. 确认 MySQL 8.0 正在运行，账号为 `root/123456`。
4. 在 IDEA Maven 面板执行：

```bash
mvn spring-boot:run
```

5. 浏览器访问：

```text
http://localhost:8080/
```

## 部署到 Tomcat 10.1

执行：

```bash
mvn clean package
```

将 `target/pet-mall.war` 复制到 Tomcat 10.1 的 `webapps` 目录，启动 Tomcat 后访问：

```text
http://localhost:8080/pet-mall/
```

## 功能说明

- 普通用户：直接注册、登录、浏览商品、加入购物车、提交订单、在商家发货前取消订单。
- 商家：注册时生成商家申请记录，可登录后台查看状态；管理员审核通过后才能上架商品；商家不能购物；商家可查看自己商品产生的订单并发货，也可编辑、下架、重新上架自己未被打回的商品。
- 管理员：通过三个独立页面处理商家申请审批、账号管理、所有商家商品；可启用/禁用普通用户和商家账号，可打回商品但不修改商家商品内容。

## 主要目录

```text
src/main/java/com/example/petmall
├── controller   页面和业务入口
├── mapper       MyBatis Mapper 接口
├── model        实体与视图对象
├── service      业务规则与事务处理
└── util         密码与 Web 工具

src/main/resources
├── mapper       MyBatis XML 映射
├── templates    Thymeleaf 页面
├── static       CSS 与图片资源
├── schema.sql   建表脚本
└── data.sql     初始数据
```

## 账号分表说明

系统不再使用单一 users 表保存全部角色账号，而是使用 `admin_accounts`、`customer_accounts`、`merchant_accounts` 三张表分别保存管理员、普通用户和商家账号。业务层仍通过统一的 User 模型承载登录态，MyBatis 在查询时进行角色归一化。
