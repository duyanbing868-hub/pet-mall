# Pet Mall Backend

Spring Boot backend for the Pet Mall project.

## Configuration

Use environment variables for local database credentials:

```bash
DB_URL=jdbc:mysql://127.0.0.1:3306/pet_mall?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your-local-password
```

AI API keys are stored through the admin AI configuration page. Do not commit real keys.

## Run

```bash
mvn spring-boot:run
```

## Build

```bash
mvn clean package
```
