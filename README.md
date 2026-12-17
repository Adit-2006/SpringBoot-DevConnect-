# DevConnect — Spring Boot Lab 01

## Group / Author
- **Author:** Adit T Krishnadas *(add any additional group member names/roll numbers here before final submission)*

## Tech Stack
- Java 25, Spring Boot 4.1.2 (Web, Spring Data JPA, Validation)
- PostgreSQL (via `org.postgresql:postgresql`)
- Maven Wrapper (`./mvnw`)

---

## Setup & Database Instructions

1. **Create a PostgreSQL database and user** (or use your existing `devconnecta` database):
   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your_password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

2. **Configure database connection** via environment variables (or edit `src/main/resources/application.properties`):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
   export DB_USERNAME=devconnect_a
   export DB_PASSWORD=your_password
   ```
   `spring.jpa.hibernate.ddl-auto=update` is enabled in `src/main/resources/application.properties` so tables (`developers`, `skills`, `developer_skills`, `projects`, `project_tech_stack`, `project_members`) are created/updated automatically on startup.

3. **Build and run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

4. **Run unit & controller tests:**
   ```bash
   ./mvnw test
   ```

---

## Endpoint List

### Health & Status
| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/helath` | Legacy plain-text liveness check | `200 OK` |
| `GET` | `/api/v1/status` | JSON service status check | `200 OK` |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer profile | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve a developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill name (case-insensitive, deduplicated) | `200 OK`, `400 Bad Request` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement update of a developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve a project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/developers/{id}` | Retrieve all projects where developer is owner or member | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by tech-stack skill name (case-insensitive, deduplicated) | `200 OK`, `400 Bad Request` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

---

## Request / Response DTO Contracts

### 1. Developer DTOs
- **`CreateDeveloperRequestDTO` (`POST`) & `UpdateDeveloperRequestDTO` (`PUT`)**
  - `name` (`String`, required): 2–100 characters.
  - `email` (`String`, required, unique): Valid email address.
  - `phoneNumber` (`String`, required, unique): E.164 format (e.g., `+919876543210`).
  - `bio` (`String`, required): Up to 2000 characters.
  - `githubUrl` (`String`, optional): Valid URL.
  - `linkedInUrl` (`String`, optional): Valid URL.
  - `yearsOfExperience` (`Double`, optional): `0`–`60`.
  - `skillIds` (`List<Long>`, optional): Existing `Skill` IDs resolved via `SkillRepository`.
  - `skills` (`List<String>`, optional): Skill names resolved case-insensitively (created with `"General"` category if not already present).
- **`PatchDeveloperRequestDTO` (`PATCH`)**: All fields above are optional.
- **`DeveloperResponseDTO`**
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` (`List<SkillSummaryDTO>` with `id`, `name`, `category`), `createdAt`, `updatedAt`.
  - Generated `id`, `createdAt`, and `updatedAt` are server-controlled.

### 2. Project DTOs
- **`CreateProjectRequestDTO` (`POST`) & `UpdateProjectRequestDTO` (`PUT`)**
  - `projectTitle` (`String`, required): Unique per owner (case-insensitive).
  - `description` (`String`, required): Up to 2000 characters.
  - `ownerId` (`Long`, required): Must reference an existing `Developer`.
  - `githubUrl` (`String`, optional): Valid URL.
  - `skillIds` (`List<Long>`, optional): Existing `Skill` IDs for `techStack`.
  - `techStack` (`List<String>`, optional): Skill names resolved case-insensitively.
  - `members` (`List<ProjectMemberRequestDTO>`, optional): Each item contains `developerId` (`Long`, required) and `role` (`OWNER`, `LEAD`, `MAINTAINER`, `CONTRIBUTOR`, `REVIEWER`; defaults to `CONTRIBUTOR`).
- **`PatchProjectRequestDTO` (`PATCH`)**: All fields above are optional.
- **`ProjectResponseDTO`**
  - `projectId`, `projectTitle`, `description`, `githubUrl`, `owner` (`DeveloperSummaryDTO`: `id`, `name`, `email`), `techStack` (`List<SkillSummaryDTO>`), `members` (`List<ProjectMemberSummaryDTO>`: `developerId`, `developerName`, `developerEmail`, `role`, `joinedAt`), `createdAt`.

### `PUT` vs `PATCH` Semantics (Omitted & Explicit `null` Handling)
- **`PUT` (Full Update):** Replaces the full mutable state of the resource. Required fields must be provided; any omitted or `null` optional fields (such as `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`, `techStack`, `members`) overwrite/clear the previous values. Server-controlled fields (`id`/`projectId`, `createdAt`) are preserved.
- **`PATCH` (Partial Update):**
  - **Omitted fields** are tracked with presence flags and **remain completely unchanged**.
  - **Explicit `null` on optional nullable fields** (`githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`/`skillIds`, `techStack`, `members`) **clears** the field (`null` or empty collection).
  - **Explicit `null` on required non-nullable fields** (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `description`, `ownerId`) is rejected with `400 Bad Request`.

---

## Verification & Postman Collection

A ready-to-import Postman collection is included at:
- [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json)

### Checks Performed
1. **Automated Unit & MockMvc Tests (`./mvnw test`)**: 21/21 tests passing covering DTO mapping, PUT vs PATCH semantics, conflict/not-found/bad-request error paths, skill search, and projects-by-developer lookup.
2. **End-to-End Live PostgreSQL Verification**:
   - Created two developers (`201 Created`) and verified duplicate email/phone conflict (`409 Conflict`).
   - Retrieved developer by ID (`200 OK`), listed all developers (`200 OK`), and verified unknown ID (`404 Not Found`).
   - Verified `PUT` full update and `PATCH` partial update (confirming untouched fields remained unchanged and explicit `null` cleared `githubUrl`).
   - Searched developers by matching skill (`java`) and non-matching skill (`Rust` -> `200 OK`, `[]`).
   - Created a project with `ownerId`, `techStack`, and `members` (`201 Created`), verified duplicate title conflict for same owner (`409 Conflict`), and unknown owner (`404 Not Found`).
   - Verified `GET /api/v1/projects/developers/{id}` for both owner and member developer IDs, and `404 Not Found` for an unknown developer ID.
   - Verified `PUT` and `PATCH` on project (including member role update from `CONTRIBUTOR` to `LEAD`) and skill search (`spring boot` vs `Rust`).
   - Stopped and restarted the Spring Boot application against PostgreSQL and confirmed all changes persisted across restart with clean DTO JSON (no recursive entity graphs).

### Incomplete / Pending Submission Steps
- Update group member details in this `README.md` if submitting as a team.
- Commit and push the latest changes to the remote Git repository, and confirm repository visibility for the instructor.
