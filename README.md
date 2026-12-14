# DevConnect

A Spring Boot REST API for connecting developers, showcasing skills, and collaborating on projects.

## Tech Stack
- **Java 17+** & **Spring Boot 4.1.2**
- **Spring Web MVC** (REST Controllers + DTOs)
- **Spring Data JPA / Hibernate**
- **Bean Validation** (`jakarta.validation`)
- **Databases**: H2 in-memory (default for zero-config local dev & tests) and PostgreSQL (`postgres` profile)

---

## Project Structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/          # REST endpoints (Health, Developer, Project)
├── dto/                 # Request & Response DTOs with validation
├── exception/           # Custom exceptions & GlobalExceptionHandler
├── model/               # JPA Entities & Enums (Developer, Skill, Project, ProjectMember)
├── repository/          # Spring Data JPA Repositories
└── service/             # Business logic interfaces & implementations
```

---

## Getting Started

### Run Locally (Default H2 Database)
```bash
./mvnw spring-boot:run
```
- Server runs on `http://localhost:8080`
- H2 Console available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:devconnectdb`)

### Run with PostgreSQL
Ensure PostgreSQL is running (default DB: `devconnectB`), then activate the `postgres` profile:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```
Override connection details via environment variables if needed: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

### Run Tests
```bash
./mvnw test
```

---

## API Reference

### Health & Status
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/health` | Basic liveness check |
| `GET` | `/api/v1/status` | Service metadata & timestamp |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/developers` | Register a developer (validates fields & checks email/phone uniqueness) |
| `GET` | `/api/v1/developers` | List all developers |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID |
| `GET` | `/api/v1/developers/search?skill=Java&city=Bangalore` | Search developers by skill (optional city filter) |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of a developer profile |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer fields |
| `DELETE` | `/api/v1/developers/{id}` | Delete a developer |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/projects` | Create a project (automatically adds owner as `OWNER` member) |
| `GET` | `/api/v1/projects` | List all projects (optional `?status=OPEN`) |
| `GET` | `/api/v1/projects/{id}` | Get project by ID |
| `PATCH` | `/api/v1/projects/{id}/status?status=IN_PROGRESS` | Update project status |
| `DELETE` | `/api/v1/projects/{id}` | Delete a project |
| `POST` | `/api/v1/projects/{id}/members` | Add a developer to a project |
| `GET` | `/api/v1/projects/{id}/members` | List project members |
| `DELETE` | `/api/v1/projects/{id}/members/{developerId}` | Remove a member from a project |

---

## Sample Requests

```bash
# Create a developer
curl -X POST http://localhost:8080/api/v1/developers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Abhimanyu",
    "email": "abhimanyu@devconnect.io",
    "phoneNumber": "9876543210",
    "bio": "Backend engineer",
    "city": "Bangalore",
    "yearsOfExperience": 3.5,
    "gitHubUrl": "abhimanyu-dev",
    "skills": ["Java", "Spring Boot"]
  }'

# Search by skill
curl "http://localhost:8080/api/v1/developers/search?skill=Java"
```

