# TaskFlow — Task Management Service

[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8%2B-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Build](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)

A Spring Boot RESTful backend and single-page web workspace for managing users, task ownership, priorities, due dates, and workflow statuses with MySQL persistence and BCrypt credential hashing.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [REST API Reference](#rest-api-reference)
- [Error Handling](#error-handling)
- [Security & Data Integrity](#security--data-integrity)
- [Testing](#testing)
- [Branching & Pull Request Workflow](#branching--pull-request-workflow)

---

## Features

- **User Lifecycle Management**: Create, list, retrieve, update, and delete users with email uniqueness enforcement.
- **Task Workflow Management**: Create, update, filter, and delete tasks assigned to users with status transitions (`PENDING`, `IN_PROGRESS`, `COMPLETED`) and priority levels (`LOW`, `MEDIUM`, `HIGH`).
- **Flexible Querying**: Filter tasks by user ID, user + status, global status, priority, or exact due date (`YYYY-MM-DD`).
- **Credential Security**: Passwords are hashed using `BCryptPasswordEncoder` before persistence, constrained to the 72 UTF-8 byte BCrypt input limit, and never returned in API responses.
- **Standardized Error Contract**: Centralized `@RestControllerAdvice` exception handler returning consistent JSON `ErrorResponse` payloads for validation, type mismatch, not-found, and conflict errors.
- **Built-in Web Workspace**: Static HTML/CSS/JS dashboard served directly at `/` for managing users and tasks interactively.

---

## Architecture

The application follows a **layered, package-by-feature** architecture (`common`, `user`, `task`):

```text
HTTP Request (REST Client / Web UI)
        │
        ▼
  Controller Layer        (@RestController, Jakarta @Valid DTO binding)
        │
        ▼
   Service Layer          (@Service, @Transactional boundaries, business rules)
        │
        ├──▶ Mapper       (Entity ⇄ Request/Response DTO conversion)
        ▼
  Repository Layer        (Spring Data JPA repositories)
        │
        ▼
   MySQL Database         (users, tasks tables)
```

Cross-cutting concerns (`PasswordConfig`, `GlobalExceptionHandler`, `ErrorResponse`) reside in `com.example.taskmanagement.common`.

---

## Tech Stack

| Layer | Technology | Version / Notes |
| --- | --- | --- |
| Language | Java | 21 (LTS) |
| Framework | Spring Boot | 3.5.16 |
| Web | Spring Web MVC | REST API + Static UI |
| Persistence | Spring Data JPA / Hibernate | `open-in-view=false` |
| Database | MySQL | 8+ (`mysql-connector-j`) |
| Validation | Jakarta Bean Validation | Request DTO constraints |
| Security | Spring Security Crypto | `BCryptPasswordEncoder` |
| Testing | JUnit 5, AssertJ, Mockito | `spring-boot-starter-test` |
| Frontend | HTML5, CSS3, Vanilla JS | Served from `src/main/resources/static` |

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/taskmanagement/
│   │   ├── TaskManagementApplication.java
│   │   ├── common/
│   │   │   ├── config/PasswordConfig.java
│   │   │   └── exception/
│   │   │       ├── ErrorResponse.java
│   │   │       └── GlobalExceptionHandler.java
│   │   ├── task/
│   │   │   ├── controller/TaskController.java
│   │   │   ├── dto/{request,response}/
│   │   │   ├── exception/TaskNotFoundException.java
│   │   │   ├── mapper/TaskMapper.java
│   │   │   ├── model/{Task,TaskPriority,TaskStatus}.java
│   │   │   ├── repository/TaskRepository.java
│   │   │   └── service/TaskService.java
│   │   └── user/
│   │       ├── controller/UserController.java
│   │       ├── dto/{request,response}/
│   │       ├── exception/{UserAlreadyExistsException,UserNotFoundException}.java
│   │       ├── mapper/UserMapper.java
│   │       ├── model/User.java
│   │       ├── repository/UserRepository.java
│   │       └── service/UserService.java
│   └── resources/
│       ├── application.properties
│       └── static/{index.html,app.js,styles.css,growfin-logo.svg}
└── test/
    └── java/com/example/taskmanagement/
        ├── common/config/PasswordConfigTest.java
        ├── task/mapper/TaskMapperTest.java
        └── user/mapper/UserMapperTest.java
```

---

## Prerequisites

- **JDK 21+** (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- **MySQL 8.0+** running locally or accessible over TCP

---

## Configuration

All runtime settings in [`src/main/resources/application.properties`](src/main/resources/application.properties) support environment variable overrides so credentials are never committed to source control:

| Environment Variable | Default Value | Description |
| --- | --- | --- |
| `SPRING_APPLICATION_NAME` | `taskmanagement` | Spring application name |
| `SERVER_PORT` | `8080` | HTTP server port |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/taskmanagement?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC connection string |
| `SPRING_DATASOURCE_USERNAME` | `root` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | _(empty; falls back to `MYSQL_PASSWORD`)_ | Database password |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Hibernate schema management mode |
| `SPRING_JPA_SHOW_SQL` | `true` | Log generated SQL statements |
| `SPRING_JPA_OPEN_IN_VIEW` | `false` | Disable Open Session in View anti-pattern |

---

## Getting Started

### 1. Create the MySQL Database

```sql
CREATE DATABASE IF NOT EXISTS taskmanagement;
```

### 2. Configure Credentials & Run the Application

**Windows (PowerShell):**

```powershell
$env:SPRING_DATASOURCE_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```

**macOS / Linux (Bash):**

```bash
export SPRING_DATASOURCE_PASSWORD="your-mysql-password"
mvn spring-boot:run
```

### 3. Open the Application

- **Web Workspace**: `http://localhost:8080/`
- **Users API**: `http://localhost:8080/api/users`
- **Tasks API**: `http://localhost:8080/api/tasks`

---

## REST API Reference

### Users (`/api/users`)

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| `POST` | `/api/users` | Create a new user | `201 Created` |
| `GET` | `/api/users` | List all users | `200 OK` |
| `GET` | `/api/users/{id}` | Get user by ID | `200 OK` |
| `PUT` | `/api/users/{id}` | Update user name and email | `200 OK` |
| `DELETE` | `/api/users/{id}` | Delete user by ID | `204 No Content` |

<details>
<summary>Example: Create User (<code>POST /api/users</code>)</summary>

**Request Body:**

```json
{
  "name": "Alex Morgan",
  "email": "alex@example.com",
  "password": "Password@123"
}
```

**Response (`201 Created`):**

```json
{
  "id": 1,
  "name": "Alex Morgan",
  "email": "alex@example.com"
}
```

</details>

### Tasks (`/api/tasks`)

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| `POST` | `/api/tasks` | Create a task assigned to a user | `201 Created` |
| `GET` | `/api/tasks` | List all tasks (optional `?dueDate=YYYY-MM-DD`) | `200 OK` |
| `GET` | `/api/tasks/{id}` | Get task by ID | `200 OK` |
| `GET` | `/api/tasks/user/{userId}` | Get tasks for a user (optional `?status=...`) | `200 OK` |
| `GET` | `/api/tasks/status/{status}` | Filter tasks by `PENDING`, `IN_PROGRESS`, or `COMPLETED` | `200 OK` |
| `GET` | `/api/tasks/priority/{priority}` | Filter tasks by `LOW`, `MEDIUM`, or `HIGH` | `200 OK` |
| `PUT` | `/api/tasks/{id}` | Update task title, description, and due date | `200 OK` |
| `PATCH` | `/api/tasks/{id}/status` | Update task workflow status | `200 OK` |
| `PATCH` | `/api/tasks/{id}/priority` | Update task priority | `200 OK` |
| `DELETE` | `/api/tasks/{id}` | Delete task by ID | `204 No Content` |

<details>
<summary>Example: Create Task (<code>POST /api/tasks</code>)</summary>

**Request Body:**

```json
{
  "title": "Prepare sprint review",
  "description": "Summarize completed deliverables and blockers",
  "priority": "HIGH",
  "dueDate": "2026-12-20",
  "userId": 1
}
```

**Response (`201 Created`):**

```json
{
  "id": 1,
  "title": "Prepare sprint review",
  "description": "Summarize completed deliverables and blockers",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2026-12-20",
  "userId": 1,
  "createdAt": "2026-12-09T09:00:00",
  "updatedAt": "2026-12-09T09:00:00"
}
```

</details>

---

## Error Handling

All API errors return a structured `ErrorResponse` payload:

```json
{
  "timestamp": "2026-12-09T09:05:12.143",
  "status": 400,
  "message": "Validation failed",
  "path": "/api/users",
  "errors": {
    "email": "Invalid email address"
  }
}
```

| HTTP Status | Trigger |
| --- | --- |
| `400 Bad Request` | Bean validation failure, malformed JSON, invalid enum, or parameter type mismatch |
| `404 Not Found` | `UserNotFoundException` or `TaskNotFoundException` |
| `409 Conflict` | `UserAlreadyExistsException` or database constraint violation |

---

## Security & Data Integrity

- **BCrypt Hashing**: Plaintext passwords are encoded via `BCryptPasswordEncoder` in `UserService.createUser` and never stored in plaintext.
- **BCrypt 72-Byte Limit Validation**: `CreateUserRequest` validates that UTF-8 byte length does not exceed 72 bytes to prevent silent truncation.
- **DTO Isolation**: `UserResponse` exposes only `id`, `name`, and `email`; `passwordHash` is strictly excluded from serialization.
- **Database Constraints**: `users.email` is unique at both service and schema levels; `tasks.user_id` is non-null with lazy `@ManyToOne` association.

---

## Testing

Run the unit test suite with Maven:

```powershell
mvn test
```

> **Note:** Unit tests for mappers and password hashing run without requiring a live MySQL instance.

---

## Branching & Pull Request Workflow

This repository follows a structured feature-branch workflow:

1. Branch off `main` using descriptive prefixes:
   - `feat/<topic>` — new features or domain capabilities
   - `fix/<topic>` — bug fixes
   - `test/<topic>` — test coverage additions
   - `docs/<topic>` — documentation improvements
   - `chore/<topic>` — CI, tooling, and maintenance
2. Use [Conventional Commits](https://www.conventionalcommits.org/) (e.g., `feat(task): ...`, `test(user): ...`, `docs: ...`).
3. Ensure `mvn test` passes locally and no secrets are included before opening a Pull Request into `main`.
