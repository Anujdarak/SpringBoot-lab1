# DevConnect API: Lab 01

**Group A** (starter: `ayushsharmasst/DevConnect-2`)

A Spring Boot REST API for developer profiles and projects. Both modules (Developer and Project) use
request/response DTOs at the API boundary, a service layer with dedicated mapper classes, and Spring Data JPA
repositories backed by PostgreSQL.

## Setup

**Requirements:** Java 17+, PostgreSQL. Maven comes with the project through `mvnw`.

1. Create the database and user that `application.properties` expects:
   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your-password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
2. Pass the password as an environment variable. It is never stored in the repository:
   ```powershell
   $env:DB_PASSWORD = "your-password"      # PowerShell
   ```
   ```bash
   export DB_PASSWORD=your-password        # bash
   ```
3. Run the app:
   ```
   ./mvnw spring-boot:run
   ```
   The app listens on `http://localhost:8080`. Hibernate creates the tables (`ddl-auto=update`).
   `GET /health` confirms the app is up.

**Seed data:** the API has no skill endpoints, so on first start, when the `skills` table is empty, the app
inserts these skills:

| id | name | category |
|---|---|---|
| 1 | Java | Language |
| 2 | Python | Language |
| 3 | JavaScript | Language |
| 4 | Spring Boot | Framework |
| 5 | React | Framework |
| 6 | PostgreSQL | Database |
| 7 | Docker | DevOps |

Developers and projects refer to skills by these IDs.

## Endpoints

### Developers: `/api/v1/developers`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | CreateDeveloperRequestDTO | 201 DeveloperResponseDTO | 400 invalid body, 404 unknown skill ID, 409 duplicate email or phone |
| GET | `/api/v1/developers` | none | 200 `List<DeveloperSummaryDTO>` | none |
| GET | `/api/v1/developers/{id}` | none | 200 DeveloperResponseDTO | 404 |
| PUT | `/api/v1/developers/{id}` | ReplaceDeveloperRequestDTO | 200 DeveloperResponseDTO | 400, 404 (developer or skill), 409 |
| PATCH | `/api/v1/developers/{id}` | PatchDeveloperRequestDTO | 200 DeveloperResponseDTO | 400, 404 (developer or skill), 409 |
| GET | `/api/v1/developers/search?skill={name}` | none | 200 `List<DeveloperSummaryDTO>` | none (200 `[]` when nothing matches) |

### Projects: `/api/v1/projects`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/projects` | CreateProjectRequestDTO | 201 ProjectResponseDTO | 400, 404 unknown owner or skill, 409 duplicate title for the same owner |
| GET | `/api/v1/projects` | none | 200 `List<ProjectSummaryDTO>` | none |
| GET | `/api/v1/projects/{id}` | none | 200 ProjectResponseDTO | 404 |
| PUT | `/api/v1/projects/{id}` | ReplaceProjectRequestDTO | 200 ProjectResponseDTO | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | PatchProjectRequestDTO | 200 ProjectResponseDTO | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill={name}` | none | 200 `List<ProjectSummaryDTO>` | none (200 `[]` when nothing matches) |
| GET | `/api/v1/projects/developers/{id}` | none | 200 `List<ProjectSummaryDTO>` | 404 unknown developer |

**Skill search:** it matches the skill name exactly, ignoring case (`java` matches `Java`, `jav` does not).
Each developer or project appears at most once in the results.

**Projects by developer:** it returns the projects the developer **owns**, plus the projects they are a
**member** of through `ProjectMember`, with no duplicates.

## Request DTOs

Clients never send generated IDs (`id`) or server-managed timestamps (`createdAt`, `updatedAt`).
Related records are referenced by ID, and the service looks each one up before linking it.

### Developer

| Field | Create (POST) | Replace (PUT) | Patch (PATCH) |
|---|---|---|---|
| `name` | required, 2–100 chars | required | optional |
| `email` | required, valid email, unique | required, unique | optional, unique |
| `phoneNumber` | required, E.164 (`+919876543210`), unique | required, unique | optional, unique |
| `bio` | required, ≤ 2000 chars | required | optional |
| `githubUrl` | optional URL | optional; **omitted = cleared** | optional |
| `linkedInUrl` | optional URL | optional; **omitted = cleared** | optional |
| `yearsOfExperience` | required, 0–60 | required | optional |
| `skillIds` | optional list of skill IDs (default `[]`) | **required** (`[]` = no skills) | optional; replaces the whole set |

### Project

| Field | Create (POST) | Replace (PUT) | Patch (PATCH) |
|---|---|---|---|
| `title` | required, unique per owner (case-insensitive) | required, unique per owner | optional, unique per owner |
| `description` | required, ≤ 255 chars | required | optional |
| `githubUrl` | optional URL | optional; **omitted = cleared** | optional |
| `ownerId` | required, must be an existing developer | not accepted: the owner is fixed at creation | not accepted |
| `skillIds` | optional (default `[]`) | **required** (`[]` = empty tech stack) | optional; replaces the whole stack |

### PUT and PATCH

- **PUT (full update):** replaces every client-editable field. Optional fields that are left out are set to
  `null`, and `skillIds` must be sent. `id`, `createdAt` and the project owner never change.
- **PATCH (partial update):** changes only the fields that are sent. **A field left out or sent as explicit
  `null` stays unchanged**, so `null` never clears a value; use PUT to clear an optional field. If `skillIds`
  is sent, it replaces the whole list.
- **Create, PUT and PATCH: separate DTOs.** The create and PUT DTOs differ in `skillIds` (optional on create,
  required on PUT) and in `ownerId` (projects only). PATCH fields are all optional.

## Response DTOs

| DTO | Fields | Used by |
|---|---|---|
| `DeveloperResponseDTO` | `id, name, email, phoneNumber, bio, yearsOfExperience, githubUrl, linkedInUrl, skills[] (SkillSummaryDTO), activeProjectCount (number of owned projects), createdAt, updatedAt` | single developer |
| `DeveloperSummaryDTO` | `id, name, email, yearsOfExperience, skills[] (names)` | list, search |
| `ProjectResponseDTO` | `id, title, description, githubUrl, owner (DeveloperRefDTO), techStack[] (SkillSummaryDTO), memberCount, createdAt` | single project |
| `ProjectSummaryDTO` | `id, title, owner (DeveloperRefDTO), techStack[] (names), createdAt` | list, search, by developer |
| `SkillSummaryDTO` | `id, name, category` | nested |
| `DeveloperRefDTO` | `id, name` | nested owner reference |

Related records appear only as these small summary DTOs, so no entity is returned and the JSON has no
recursive relationships.

## Project structure

```
controller/   HTTP input/output only; delegates to services
dto/          developer/, project/, skill/ request and response records
mapper/       DeveloperMapper, ProjectMapper, SkillMapper (entity <-> DTO, used by services)
service/      interfaces + Impl/ (business rules, duplicate checks, relationship resolution)
              SkillResolver: turns skillIds into Skill entities via SkillRepository
repository/   DeveloperRepository, ProjectRepository, SkillRepository
exception/    ResourceNotFoundException (404), DuplicateResourceException (409)
config/       SkillSeeder
model/        JPA entities
```

### Repository queries

- **JpaRepository built-ins:** `findById`, `findAll`, `findAllById`, `existsById` and `save` handle standard
  persistence.
- **Duplicate checks (derived methods):** `existsByEmailOrPhoneNumber`, `existsByEmailAndDeveloperIdNot`,
  `existsByPhoneNumberAndDeveloperIdNot`, `existsByOwner_DeveloperIdAndProjectTitleIgnoreCase` and
  `...AndProjectIdNot`.
- **JPQL with parameter binding and `DISTINCT`:**
  - `findBySkillName`: `Developer JOIN d.skills`
  - `findByTechStackSkillName`: `Project JOIN p.techStack`
  - `findAllByDeveloperId`: `Project LEFT JOIN p.members`, matching on the owner or a member

### Fixes made to the starter

- **App startup:** `ProjectMember` used `@ManyToMany` on single-valued fields, which stops Hibernate from
  starting. It now uses `@ManyToOne`.
- **Developer skill search:** the JPQL compared `LOWER(s)` instead of `LOWER(s.name)`.
- **Native query:** a broken, unused native query was removed from `DeveloperRepository`.
- **Developer create:** `yearsOfExperience` was not saved on create.
- **Project count:** `Developer.getActiveProjectCount()` threw a NullPointerException for a new developer.
- **Project tech stack:** `Project.setTechStack` added to the existing list instead of replacing it.

## Checks performed

Every check was run end to end; the full request list is in
`postman/DevConnect-Lab01.postman_collection.json`. To run it, import the collection into Postman, set
`baseUrl` (default `http://localhost:8080`), and run the folders in order on an empty database.

| Check | Result |
|---|---|
| Create developer or project, then GET by ID | 201, then 200 with the same data |
| List developers and projects | 200; summary DTOs |
| PUT developer and project | 200; all fields replaced; `createdAt` unchanged; developer `updatedAt` refreshed |
| PATCH developer (`bio` only, plus `githubUrl: null`) | 200; only `bio` changed; `githubUrl` and other fields unchanged |
| PATCH project (`description` only) | 200; other fields unchanged |
| Skill search, matching (`java`) and non-matching (`cobol`, `rust`) | 200 with results; 200 `[]` |
| Projects for a developer | 200 with the projects they own |
| Unknown ID (GET, PATCH, projects-by-developer, unknown `ownerId` or `skillIds`) | 404 |
| Duplicate email on create, duplicate email on PUT, duplicate project title for the same owner | 409 |
| Same project title for a different owner | 201 (allowed) |
| Invalid body (blank name, bad email) | 400 |
| Restart the application, then GET the developer and project again | Data persisted; updates still applied |
| Response JSON | Only DTO fields; no entity objects or recursive relationships |

## Incomplete work and limitations

- **Membership is untested:** there is no endpoint to add project members, so projects-by-developer was only
  checked for owned projects. The query also covers membership through `ProjectMember`, but that path has not
  been exercised.
- **Error bodies:** they use Spring's default format, because global exception handling was out of scope.
  Set `server.error.include-message=always` to include the error message.
- **Not in scope:** delete endpoints and pagination were not required for this lab.
