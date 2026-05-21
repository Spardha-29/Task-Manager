# Task Manager API

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue?logo=postgresql)
![JWT](https://img.shields.io/badge/Auth-JWT-yellow)
![Gemini AI](https://img.shields.io/badge/AI-Google%20Gemini-purple?logo=google)

A production-ready RESTful Task Management API built with Spring Boot. Features stateless JWT authentication, role-based access control, paginated queries, bulk operations, and AI-powered task recommendations via Google Gemini.

---

## Architecture Overview

```
┌─────────────┐     JWT      ┌──────────────────────────────────────────┐
│   Client    │ ──────────▶  │  JwtAuthenticationFilter                 │
│  (Postman)  │              │  SecurityConfig (Spring Security)        │
└─────────────┘              └────────────────┬─────────────────────────┘
                                              │
                     ┌────────────────────────▼─────────────────────────┐
                     │               Controllers                         │
                     │  AuthController  TaskController  UserController  │
                     └────────────────────────┬─────────────────────────┘
                                              │
                     ┌────────────────────────▼─────────────────────────┐
                     │                 Services                          │
                     │    AuthService    TaskService    UserService      │
                     │                      │                            │
                     │               Google Gemini AI                   │
                     └────────────────────────┬─────────────────────────┘
                                              │
                     ┌────────────────────────▼─────────────────────────┐
                     │           Repositories (Spring Data JPA)          │
                     │         TaskRepository    UserRepository          │
                     └────────────────────────┬─────────────────────────┘
                                              │
                                    ┌─────────▼────────┐
                                    │   PostgreSQL DB   │
                                    │    (Supabase)     │
                                    └──────────────────┘
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.5 |
| Security | Spring Security 6 + JJWT 0.13 |
| Persistence | Spring Data JPA + Hibernate 6 |
| Database | PostgreSQL 17 (Supabase) |
| AI Integration | Google Gemini 2.0 Flash |
| Validation | Jakarta Bean Validation |
| Mapping | ModelMapper 3 |
| Boilerplate reduction | Lombok |
| Testing | JUnit 5, Mockito, H2 (in-memory) |
| Build | Maven |

---

## Features

- **JWT Authentication** — stateless login with HS384-signed tokens (1-hour expiry)
- **BCrypt Password Hashing** — passwords never stored in plain text
- **Role-Based Access Control** — `USER` and `ADMIN` roles with method-level security (`@PreAuthorize`)
- **Full Task CRUD** — create, read, update, delete with ownership enforcement
- **Pagination & Sorting** — all list endpoints support `page`, `size`, `sort` query params
- **Bulk Task Upload** — create multiple tasks by uploading a JSON file
- **AI Recommendations** — `GET /tasks/gemini` calls Google Gemini with the user's task list and returns a prioritized recommendation
- **Global Exception Handling** — structured JSON error responses for all error types
- **Integration Tests** — full HTTP-layer tests using Spring Boot Test + H2

---

## API Reference

### Authentication

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/auth/signup` | ❌ | Register a new user |
| `POST` | `/auth/login` | ❌ | Login — returns JWT token |

**Request body (both endpoints):**
```json
{
  "email": "user@example.com",
  "password": "yourpassword"
}
```

---

### Tasks

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| `GET` | `/tasks` | ✅ | USER | Get all tasks (paginated) |
| `GET` | `/tasks/{id}` | ✅ | USER | Get task by ID (owner or ADMIN only) |
| `POST` | `/tasks` | ✅ | USER | Create a new task |
| `PUT` | `/tasks/{id}` | ✅ | USER | Update a task |
| `DELETE` | `/tasks/{id}` | ✅ | USER | Delete a task |
| `POST` | `/tasks/upload` | ✅ | USER | Bulk create from JSON file |
| `GET` | `/tasks/gemini` | ✅ | USER | Get AI-powered recommendation |

**Task body:**
```json
{
  "title": "Complete project documentation",
  "description": "Write README and API docs",
  "status": "PENDING"
}
```

**Pagination example:**
```
GET /tasks?page=0&size=10&sort=title,desc
```

---

### Users

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| `GET` | `/users/{id}` | ✅ | USER | Get user with their tasks |
| `GET` | `/users` | ✅ | ADMIN | Get all users (admin only) |

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL database (or a free [Supabase](https://supabase.com) project)
- Google Gemini API key — [get one free at aistudio.google.com](https://aistudio.google.com/apikey)

### Local Setup

**1. Clone the repository:**
```bash
git clone https://github.com/your-username/taskmanager.git
cd taskmanager
```

**2. Configure the application:**
```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```
Edit `application.properties` and fill in your database URL, credentials, and JWT secret.

**3. Set your Google API key:**
```bash
# Linux / macOS
export GOOGLE_KEY=your-gemini-api-key

# Windows PowerShell
$env:GOOGLE_KEY = "your-gemini-api-key"
```

**4. Run the application:**
```bash
./mvnw spring-boot:run
```

App starts at `http://localhost:8080`

### Running Tests
```bash
./mvnw test
```

Tests use an H2 in-memory database — no external DB required.

---

## Authentication Flow

```
POST /auth/login
      │
      ▼
 Validate credentials
      │
      ▼
 Return JWT token
      │
      ▼
Add to all requests:
Authorization: Bearer <token>
```

---

## Environment Variables

| Variable | Description | Required |
|----------|-------------|----------|
| `GOOGLE_KEY` | Google Gemini API key | Yes (for AI endpoint) |

All other config (DB, JWT secret) goes in `application.properties` (gitignored).

---

## Project Structure

```
src/
├── main/java/com/example/taskmanager/
│   ├── controller/        # REST controllers
│   ├── service/           # Business logic
│   ├── repository/        # Spring Data JPA interfaces
│   ├── model/             # JPA entities
│   ├── dto/               # Request/Response DTOs
│   ├── security/          # JWT filter, SecurityConfig, AuthenticatedUser
│   ├── exception/         # Global exception handler, custom exceptions
│   └── enums/             # Role, TaskStatus
└── test/
    ├── service/            # Unit tests (Mockito)
    └── Integration/        # Integration tests (Spring Boot Test)
```
