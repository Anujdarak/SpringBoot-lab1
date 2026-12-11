# DevConnect API: Lab 01 (Group A)

A Spring Boot REST API for developers and projects, built with DTOs, a service layer and JPA repositories
on PostgreSQL.

## Setup

1. Create the database:
   ```sql
   CREATE USER devconnect_a WITH PASSWORD 'your-password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
2. Set the password in the `DB_PASSWORD` environment variable, then run `./mvnw spring-boot:run`.
   The app starts on `http://localhost:8080`.

On first start the app adds these skills: 1 Java, 2 Python, 3 JavaScript, 4 Spring Boot, 5 React,
6 PostgreSQL, 7 Docker. Requests refer to skills by these IDs.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/api/v1/developers` | 201 | 404 skill, 409 duplicate email/phone |
| GET | `/api/v1/developers` | 200 | none |
| GET | `/api/v1/developers/{id}` | 200 | 404 |
| PUT / PATCH | `/api/v1/developers/{id}` | 200 | 404, 409 |
| GET | `/api/v1/developers/search?skill=java` | 200 (`[]` if none) | none |
| POST | `/api/v1/projects` | 201 | 404 owner/skill, 409 duplicate title for the same owner |
| GET | `/api/v1/projects` | 200 | none |
| GET | `/api/v1/projects/{id}` | 200 | 404 |
| PUT / PATCH | `/api/v1/projects/{id}` | 200 | 404, 409 |
| GET | `/api/v1/projects/search?skill=java` | 200 (`[]` if none) | none |
| GET | `/api/v1/projects/developers/{id}` | 200 (projects owned or joined) | 404 |

An invalid request body returns 400. Skill search ignores case and returns each result only once.

## Request fields

**Developer:** `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds`

**Project:** `title`, `description`, `githubUrl`, `ownerId` (create only), `skillIds`

- **POST:** all fields are required except the URLs and `skillIds`.
- **PUT (full update):** replaces every field. A URL that is left out is cleared, and `skillIds` is required
  (`[]` = none).
- **PATCH (partial update):** changes only the fields that are sent. A field left out or sent as `null` stays
  unchanged. `skillIds`, if sent, replaces the whole list.
- **Server-managed:** `id`, `createdAt`, `updatedAt` and a project's owner can't be set or changed by
  updates.

## Response fields

- **Developer:** `id, name, email, phoneNumber, bio, yearsOfExperience, githubUrl, linkedInUrl,
  skills[{id,name,category}], activeProjectCount, createdAt, updatedAt`. Lists return a summary:
  `id, name, email, yearsOfExperience, skills[names]`.
- **Project:** `id, title, description, githubUrl, owner{id,name}, techStack[{id,name,category}],
  memberCount, createdAt`. Lists return a summary: `id, title, owner{id,name}, techStack[names], createdAt`.

## Checks performed

The full request list is in `postman/DevConnect-Lab01.postman_collection.json`.

- **Records:** create, get by ID, list, PUT, and PATCH (untouched fields stay unchanged).
- **Searches:** skill search with matching and non-matching skills; projects by developer.
- **Errors:** unknown IDs return 404; a duplicate email, phone or project title returns 409.
- **Persistence:** data is still there after an application restart.
- **Response JSON:** only DTO fields, with no nested entities.

## Incomplete work

- **Project members:** there is no endpoint for adding them, so projects by developer was only tested
  for owned projects.
