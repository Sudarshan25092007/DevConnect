# DevConnect API

**Group:** Group A  
**Starter Repository:** `https://github.com/ayushsharmasst/DevConnect-2`  
**Submitted Repository:** `https://github.com/Sudarshan25092007/DevConnect`

A Spring Boot REST API for managing **Developers**, **Projects**, **Skills**, and **Project Memberships** backed by PostgreSQL and Spring Data JPA, using dedicated Request and Response DTOs at all API boundaries.

---

## Tech Stack

- **Java 17+** (compiled with Java 17 target)
- **Spring Boot 4.1.2** (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **PostgreSQL** (`org.postgresql:postgresql`, connected via Supabase Session Pooler or local PostgreSQL)
- **H2 Database** (`test` scope for isolated automated integration tests)
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)

---

## Setup & Database Configuration

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Sudarshan25092007/DevConnect.git
   cd DevConnect
   ```

2. **Configure database credentials locally (do not commit secrets):**  
   [`src/main/resources/application.properties`](src/main/resources/application.properties) automatically loads `optional:classpath:application-local.properties` (excluded via `.gitignore`) or reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables.

   Create `src/main/resources/application-local.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://<HOST>:5432/<DATABASE>?sslmode=require
   spring.datasource.username=<USERNAME>
   spring.datasource.password=<PASSWORD>
   ```
   *(For local PostgreSQL without SSL, omit `?sslmode=require`.)*

3. **Run the application:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   The server starts on `http://localhost:8080`, and Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates/updates the `developers`, `projects`, `skills`, `developer_skills`, `project_tech_stack`, and `project_members` tables.

4. **Run automated tests:**
   ```powershell
   .\mvnw.cmd clean test
   ```

---

## API Endpoints

### Health & Status
| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `GET` | `/health` | Basic liveness check | `200 OK` |
| `GET` | `/api/v1/status` | Application status, version, and timestamp | `200 OK` |

### Developer Endpoints (`/api/v1/developers`)
| Method | Endpoint | Description | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer | `CreateDeveloperRequestDTO` | `DeveloperResponseDTO` | `201 Created`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | — | `List<DeveloperResponseDTO>` | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | — | `DeveloperResponseDTO` | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of developer | `UpdateDeveloperRequestDTO` | `DeveloperResponseDTO` | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `PatchDeveloperRequestDTO` | `DeveloperResponseDTO` | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=...` | Search developers by skill (case-insensitive) | — | `List<DeveloperResponseDTO>` | `200 OK`, `404 Not Found` |

### Project Endpoints (`/api/v1/projects`)
| Method | Endpoint | Description | Request DTO | Response DTO | Status Codes |
|---|---|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project | `CreateProjectRequestDTO` | `ProjectResponseDTO` | `201 Created`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | — | `List<ProjectResponseDTO>` | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | — | `ProjectResponseDTO` | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update of project | `UpdateProjectRequestDTO` | `ProjectResponseDTO` | `200 OK`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `PatchProjectRequestDTO` | `ProjectResponseDTO` | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by tech stack skill (case-insensitive) | — | `List<ProjectResponseDTO>` | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/developers/{id}` | List projects owned by or involving developer ID | — | `List<ProjectResponseDTO>` | `200 OK`, `404 Not Found` |

---

## Request & Response DTO Field Descriptions

### Developer DTOs (`com.devconnect.DevConnect.dto.developer`)

- **`CreateDeveloperRequestDTO` / `UpdateDeveloperRequestDTO`**
  - `name` (`String`, required, 2–100 chars)
  - `email` (`String`, required, valid email, unique across developers)
  - `phoneNumber` (`String`, required, E.164 format e.g. `+919876543210`, unique across developers)
  - `bio` (`String`, required, max 2000 chars)
  - `githubUrl` (`String`, optional, valid URL)
  - `linkedInUrl` (`String`, optional, valid URL)
  - `yearsOfExperience` (`Double`, required, `0`–`60`)
  - `skills` (`List<String>`, optional skill names resolved via `SkillRepository`)

- **`PatchDeveloperRequestDTO`**
  - All fields optional (`name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`).

- **`DeveloperResponseDTO`**
  - `id` (`Long`, server-generated)
  - `name` (`String`)
  - `email` (`String`)
  - `bio` (`String`)
  - `yearsOfExperience` (`Double`)
  - `githubUrl` (`String`)
  - `linkedinUrl` (`String`)
  - `skills` (`List<String>`, sorted skill names)
  - `activeProjectCount` (`int`, derived from owned projects)
  - `createdAt` (`LocalDateTime`, server-managed, immutable)
  - `updatedAt` (`LocalDateTime`, server-managed)

### Project DTOs (`com.devconnect.DevConnect.dto.project`)

- **`CreateProjectRequestDTO` / `UpdateProjectRequestDTO`**
  - `projectTitle` (`String`, required, 2–150 chars; unique per `ownerId`)
  - `description` (`String`, required, max 2000 chars)
  - `ownerId` (`Long`, required; must reference an existing `Developer`)
  - `githubUrl` (`String`, optional, valid URL)
  - `techStack` (`List<String>`, optional skill names resolved via `SkillRepository`)
  - `members` (`List<ProjectMemberRequestDTO>`, optional; each item has `developerId` and optional `role` in `{OWNER, ADMIN, MENTOR, CONTRIBUTOR}`, defaulting to `CONTRIBUTOR`)

- **`PatchProjectRequestDTO`**
  - All fields optional (`projectTitle`, `description`, `ownerId`, `githubUrl`, `techStack`, `members`).

- **`ProjectResponseDTO`**
  - `projectId` (`Long`, server-generated)
  - `projectTitle` (`String`)
  - `description` (`String`)
  - `techStack` (`List<String>`, sorted skill names)
  - `ownerId` (`Long`) & `ownerName` (`String`)
  - `githubUrl` (`String`)
  - `members` (`List<ProjectMemberSummaryDTO>` with `developerId`, `developerName`, `role`, `joinedAt`)
  - `createdAt` (`LocalDateTime`, server-managed, immutable)

---

## Update & Mapping Behavior (`PUT` vs `PATCH` & Assumptions)

- **Server-controlled fields**: Generated IDs (`developerId`, `projectId`), `createdAt`, `updatedAt`, and `joinedAt` are managed by the server/JPA lifecycle hooks (`@PrePersist` / `@PreUpdate`) and preserved on updates.
- **Full update (`PUT`)**: Replaces all updatable fields on the target entity. Omitted optional fields (e.g., `githubUrl`, `linkedInUrl`, `skills`, `techStack`, `members`) overwrite/clear existing values.
- **Partial update (`PATCH`)**: Omitted fields and **explicit `null` values** in `PatchDeveloperRequestDTO` / `PatchProjectRequestDTO` are ignored so existing persisted values remain unchanged. Blank `name`/`bio`/`email`/`phoneNumber`/`projectTitle`/`description` strings are also ignored on `PATCH`.
- **Skill resolution assumption**: Skills supplied by name (`List<String>`) are looked up case-insensitively via `SkillRepository.findFirstByNameIgnoreCase`. Because `Skill.category` is non-nullable in the schema, any new skill created automatically from a request defaults its `category` to `"General"`.
- **Member role assumption**: When `role` is omitted in a `ProjectMemberRequestDTO`, it defaults to `ProjectMemberRole.CONTRIBUTOR`.
- **Incomplete / out-of-scope items**: Authentication, pagination, and a global `@RestControllerAdvice` handler for `MethodArgumentNotValidException` / `ErrorResponseDTO` formatting are outside Lab 01 scope (`ResourceNotFoundException` uses `@ResponseStatus(HttpStatus.NOT_FOUND)`).

---

## Verification & Postman Collection

- **Automated integration tests** (`.\mvnw.cmd clean test`):
  - `DeveloperControllerTest`: verifies `/health`, `/api/v1/status`, developer create, duplicate conflict (`409`), list all, get by ID, unknown ID (`404`), skill search (matching & nonmatching), full update (`PUT`), partial update (`PATCH` preserving untouched fields and ignoring explicit `null`), and update email conflict (`409`).
  - `ProjectControllerTest`: verifies project create (`201`) with owner/members/tech stack, duplicate `(projectTitle, ownerId)` conflict (`409`), list all, get by ID, unknown ID (`404`), skill search (matching & nonmatching), projects by developer ID (owner + member, deduplicated via `DISTINCT`), full update (`PUT`), and partial update (`PATCH`).
  - `DevConnectApplicationTests`: verifies Spring context startup and JPA repository scanning.
- **Postman Collection & Recorded Responses**:
  - Postman Collection: [DevConnect API](postman/collections/DevConnect%20API)
  - Postman Environment: [Local DevConnect.environment.yaml](postman/environments/Local%20DevConnect.environment.yaml)
  - Live Verification & Restart Results: [postman_results.md](postman_results.md)
