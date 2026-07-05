# Pet Mall

Spring Boot + Vue 的宠物商城课程项目，包含用户端、商家端、后台管理、智能客服、RAG 知识库与语音识别配置。

## Tech Stack

- Backend: Spring Boot 3.3.6, MyBatis, MySQL
- Frontend: Vue 3, Vite, Element Plus
- Runtime: JDK 21, Maven 3.9+, Node.js 18+

## Configuration

数据库连接通过环境变量配置，避免把本地密码提交到仓库：

```bash
DB_URL=jdbc:mysql://127.0.0.1:3306/pet_mall?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your-local-password
```

AI API Key 不写在代码里，请在后台管理页的 AI 配置中保存。`data.sql` 中的 `api_key` 默认为空。

## Run

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

默认前端开发服务运行在 `http://localhost:8081/`，后端运行在 `http://localhost:8080/`。

## Build

```bash
cd backend
mvn clean package

cd ../frontend
npm run build
```

## Notes

- `backend/src/main/resources/schema.sql` 和 `backend/src/main/resources/data.sql` 用于初始化演示数据。
- `spring.sql.init.mode=always` 适合课程演示；生产或长期使用请改为 `never` 并自行管理数据库迁移。
- `.env`、本地配置、构建产物、日志和上传文件已加入 `.gitignore`。
