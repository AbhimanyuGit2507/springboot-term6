# DevConnect — Group B (Spring Boot Lab 01)

A RESTful backend for connecting developers, managing skills, and collaborating on projects, built with Spring Boot and Spring Data JPA.

- **Group**: Group B (Starter: `ayushsharmasst/DevConnectGroupB`)
- **Author**: Abhimanyu Negi

---

## Tech Stack
- **Java 17+** & **Spring Boot 4.1.2**
- **Spring Web MVC** (REST Controllers & DTOs)
- **Spring Data JPA / Hibernate**
- **Bean Validation** (`jakarta.validation`)
- **Databases**: H2 in-memory (default for zero-config local dev & tests) and PostgreSQL (`postgres` profile)

---

## Database & Setup Instructions

### 1. Run Locally (Default H2 In-Memory Database)
```bash
./mvnw spring-boot:run
```
- Server runs on `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:devconnectdb`)

### 2. Run with PostgreSQL (`postgres` profile)
Set your database credentials as environment variables (no passwords are committed to the repository):
```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnectB
export DB_USERNAME=devconnect_b
export DB_PASSWORD=your_password
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### 3. Run Tests
```bash
./mvnw test
```

---

## API Endpoints

### Health & Status
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/health` | Liveness check |
| `GET` | `/api/v1/status` | Service metadata & timestamp |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Request DTO | Response |
|--------|----------|-------------|----------|
| `POST` | `/api/v1/developers` | `CreateDeveloperRequestDTO` | `201 Created` (`DeveloperResponseDTO`) / `409 Conflict` |
| `GET` | `/api/v1/developers` | — | `200 OK` (`List<DeveloperResponseDTO>`) / `204 No Content` |
| `GET` | `/api/v1/developers/{id}` | — | `200 OK` (`DeveloperResponseDTO`) / `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | `UpdateDeveloperRequestDTO` | `200 OK` (`DeveloperResponseDTO`) / `404` / `409` |
| `PATCH` | `/api/v1/developers/{id}` | `PatchDeveloperRequestDTO` | `200 OK` (`DeveloperResponseDTO`) / `404` / `409` |
| `GET` | `/api/v1/developers/search?skill=&city=` | — | `200 OK` (`List<DeveloperResponseDTO>`) / `204 No Content` |
| `GET` | `/api/v1/developers/{id}/projects` | — | `200 OK` (`List<ProjectResponseDTO>`) / `204` / `404` |
| `DELETE` | `/api/v1/developers/{id}` | — | `204 No Content` / `404 Not Found` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Request DTO | Response |
|--------|----------|-------------|----------|
| `POST` | `/api/v1/projects` | `CreateProjectRequestDTO` | `201 Created` (`ProjectResponseDTO`) / `404 Owner Not Found` |
| `GET` | `/api/v1/projects?status=` | — | `200 OK` (`List<ProjectResponseDTO>`) / `204 No Content` |
| `GET` | `/api/v1/projects/{id}` | — | `200 OK` (`ProjectResponseDTO`) / `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | `UpdateProjectRequestDTO` | `200 OK` (`ProjectResponseDTO`) / `404 Not Found` |
| `PATCH` | `/api/v1/projects/{id}` | `PatchProjectRequestDTO` | `200 OK` (`ProjectResponseDTO`) / `404 Not Found` |
| `PATCH` | `/api/v1/projects/{id}/status?status=` | — | `200 OK` (`ProjectResponseDTO`) / `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill=` | — | `200 OK` (`List<ProjectResponseDTO>`) / `204 No Content` |
| `GET` | `/api/v1/projects/developer/{developerId}` | — | `200 OK` (`List<ProjectResponseDTO>`) / `204` / `404` |
| `DELETE` | `/api/v1/projects/{id}` | — | `204 No Content` / `404 Not Found` |
| `POST` | `/api/v1/projects/{id}/members` | `AddProjectMemberRequestDTO` | `201 Created` (`ProjectMemberResponseDTO`) / `404` / `409` |
| `GET` | `/api/v1/projects/{id}/members` | — | `200 OK` (`List<ProjectMemberResponseDTO>`) / `404` |
| `DELETE` | `/api/v1/projects/{id}/members/{developerId}` | — | `204 No Content` / `404` |

---

## Request & Response Field Descriptions

### Developer DTOs
- **`CreateDeveloperRequestDTO` / `UpdateDeveloperRequestDTO`**:
  - `name` (String, required, 2–100 chars)
  - `email` (String, required, valid email, unique)
  - `phoneNumber` (String, required, 10–15 digits, unique)
  - `bio` (String, required, max 2000 chars)
  - `city` (String, optional, max 100 chars)
  - `yearsOfExperience` (Double, required, 0.0–60.0)
  - `gitHubUrl` (String, optional, GitHub username format)
  - `linkedInUrl` (String, optional, max 255 chars)
  - `skills` (List\<String\>, optional, resolved/created in `skills` table)
- **`PatchDeveloperRequestDTO`**: Same fields, all optional. **Explicit `null` or omitted fields leave the existing stored values unchanged.**
- **`DeveloperResponseDTO`**: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (sorted skill names), `createdAt`, `updatedAt`.

### Project DTOs
- **`CreateProjectRequestDTO`**: `title` (required, 3–150 chars), `description` (required, max 2000 chars), `ownerId` (required, existing Developer ID), `status` (optional, defaults to `OPEN`), `skills` (optional List\<String\>).
- **`UpdateProjectRequestDTO`**: `title` (required), `description` (required), `status` (required `ProjectStatus`), `skills` (optional List\<String\>).
- **`PatchProjectRequestDTO`**: `title`, `description`, `status`, `skills` (all optional). **Explicit `null` or omitted fields leave existing stored values unchanged.**
- **`ProjectResponseDTO`**: `id`, `title`, `description`, `status`, `ownerId`, `ownerName`, `memberCount`, `skills`, `createdAt`, `updatedAt`.

---

## Verification & Postman Collection
- Import [`DevConnect_Postman_Collection.json`](DevConnect_Postman_Collection.json) into Postman to test every endpoint.
- Automated integration tests in `DevConnectIntegrationTest` verify:
  - Developer create, duplicate email/phone (`409`), `PUT`, `PATCH` (untouched fields preserved), skill search (matching & non-matching), and unknown ID (`404`).
  - Project create, `PUT`, `PATCH`, skill search (matching & non-matching), projects-by-developer lookup (`/api/v1/developers/{id}/projects` and `/api/v1/projects/developer/{developerId}`), and project membership.
- **Incomplete Work**: None. Both Developer and Project modules are complete end-to-end.
