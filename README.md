# Task Management

A Spring Boot task management application with user management, task workflows, validation, MySQL persistence, and BCrypt password hashing.

## Requirements

- Java 21
- Maven
- MySQL 8+

## Run locally

Set the database password in the environment instead of committing it:

```powershell
$env:SPRING_DATASOURCE_PASSWORD="your-mysql-password"
mvn spring-boot:run
```

The application starts on `http://localhost:8080` by default. The database URL, username, password, and port can be overridden with the `SPRING_*` environment variables defined in `application.properties`.

## Test

```powershell
mvn test
```

## API areas

- `/api/users` — user CRUD operations
- `/api/tasks` — task CRUD operations and filtering
- `/api/tasks/{id}/status` — status updates
- `/api/tasks/{id}/priority` — priority updates

Passwords are encoded with BCrypt before persistence and are excluded from API responses.
