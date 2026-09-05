# Task Manager API

A Spring Boot REST API for task management with user registration, login, JWT authentication, task CRUD, filtering, and dashboard stats.

## Technologies
- Java 21
- Spring Boot 4.1.1
- Spring Security
- Spring Data JPA
- MySQL
- JWT
- Actuator

## Prerequisites
- Java 21+
- Maven 3.9+
- MySQL database

## Local development
1. Create a MySQL database named `task_manager`.
2. Update environment variables or the local `application.properties` values.
3. Run:

```bash
mvn spring-boot:run
```

## Production deployment
Set the following environment variables before running the app:

```bash
export DB_URL="jdbc:mysql://your-cloud-db-host:3306/task_manager?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="your_db_user"
export DB_PASSWORD="your_db_password"
export JWT_SECRET="your_long_random_secret_key"
export JWT_EXPIRATION="86400000"
export PORT="8080"
export SPRING_PROFILES_ACTIVE="prod"
```

Then run:

```bash
mvn clean package -DskipTests
java -jar target/taskmanager-0.0.1-SNAPSHOT.jar
```

## Docker
Build:

```bash
docker build -t taskmanager .
```

Run:

```bash
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://your-cloud-db-host:3306/task_manager?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
  -e DB_USERNAME="your_db_user" \
  -e DB_PASSWORD="your_db_password" \
  -e JWT_SECRET="your_long_random_secret_key" \
  -e PORT="8080" \
  taskmanager
```

## Health check
```bash
curl http://localhost:8080/actuator/health
```

## Main API endpoints
- POST /api/auth/register
- POST /api/auth/login
- POST /api/auth/logout
- POST /api/tasks
- GET /api/tasks
- GET /api/tasks/{id}
- PUT /api/tasks/{id}
- DELETE /api/tasks/{id}
- PATCH /api/tasks/{id}/status
- PATCH /api/tasks/{id}/priority
- GET /api/tasks/dashboard
