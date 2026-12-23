# Campus Equipment Lending

A Spring Boot and PostgreSQL REST API for managing campus lending desks (`LendingDeskProfile`) and the equipment they lend out (`EquipmentItem`).

This repository covers Lab 02: CRUD endpoints (excluding delete), owner lookups, case-insensitive tag search, and dedicated request/response DTOs. Authentication, pagination, global exception handling, and `DELETE` endpoints are planned for later labs.

## Setup

Install these first:
- Java 17+
- PostgreSQL running on `localhost:5432`
- Included Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux)

Create the database in `psql` (as `postgres`):

```sql
CREATE DATABASE campusequipmentlending;
```

Create a `.env` file in the project root (`.gitignore` already excludes it):

```env
DB_USERNAME=postgres
DB_PASSWORD=your_postgres_password
```

`application.properties` loads these values:

```properties
spring.config.import=optional:file:.env[.properties]
spring.datasource.url=jdbc:postgresql://localhost:5432/campusequipmentlending
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:}
```

You can also skip `.env` and set `DB_USERNAME` and `DB_PASSWORD` as environment variables.

## Running the app

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`. With `spring.jpa.hibernate.ddl-auto=update`, Hibernate automatically creates four tables:
- `lending_desk_profiles`
- `lending_desk_categories`
- `equipment_items`
- `equipment_item_categories`

## Endpoints

### Profiles (`/api/profiles`)

| Method | Path | What it does | Status codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | Create a lending desk profile | `201`, `400`, `409` |
| `GET` | `/api/profiles` | List all profiles | `200` |
| `GET` | `/api/profiles/{id}` | Get one profile by ID | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | Replace all editable fields | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | Update only the fields you send | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=` | Exact tag search (case-insensitive) | `200`, `400` |

### Listings (`/api/listings`)

| Method | Path | What it does | Status codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | Create an item under an existing desk | `201`, `400`, `404` |
| `GET` | `/api/listings` | List all equipment items | `200` |
| `GET` | `/api/listings/{id}` | Get one item by ID | `200`, `404` |
| `PUT` | `/api/listings/{id}` | Replace all editable fields | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | Update only the fields you send | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag=` | Exact tag search (case-insensitive) | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List all items owned by a desk | `200`, `404` |

## Example requests

Create a profile (`POST /api/profiles`):

```json
{
  "name": "Media Lab Lending Desk",
  "email": "media-desk@example.test",
  "summary": "Camera and audio equipment",
  "categories": ["media"]
}
```

Create a listing (`POST /api/listings`):

```json
{
  "assetName": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "categories": ["camera"],
  "ownerId": 1
}
```

Search and owner lookup examples:
- `GET /api/profiles/search?tag=MEDIA` matches `"media"` (no matches returns `200 OK []`; blank `?tag=` returns `400`)
- `GET /api/listings/search?tag=CAMERA` matches `"camera"`
- `GET /api/listings/by-owner/1` returns items owned by profile `1` (returns `404` if profile `1` does not exist)

## DTOs and design notes

Controllers never accept or return JPA entities directly. Each entity has four DTO classes in `edu.sst.campusequipmentlending.dto`:
- Profile: `LendingDeskProfileCreateRequest`, `LendingDeskProfileReplaceRequest`, `LendingDeskProfilePatchRequest`, `LendingDeskProfileResponse` (returns `id`, `name`, `email`, `summary`, `categories`)
- Listing: `EquipmentItemCreateRequest`, `EquipmentItemReplaceRequest`, `EquipmentItemPatchRequest`, `EquipmentItemResponse` (returns `id`, `assetName`, `description`, `categories`, `ownerId`, `ownerName`)

Key decisions:
- PostgreSQL generates IDs, and request DTOs exclude `id`, so clients cannot pass or overwrite it.
- Listing writes take `ownerId` (`Long`), and responses return flat `ownerId` and `ownerName` fields instead of nesting the entire desk entity. This keeps responses simple and keeps the desk's email private.
- Entities store categories with `@ElementCollection` using a `LinkedHashSet<String>`. This drops duplicate tags and preserves insertion order without a separate `Category` entity.
- `PUT` (`ReplaceRequest`) replaces the full editable record. All required fields (`name`, `email`, `summary` for profiles; `assetName`, `description`, `ownerId` for listings) must be sent, and `categories: null` clears categories to `[]`.
- `PATCH` (`PatchRequest`) updates only non-null fields. Both omitted JSON keys and explicit `null` values deserialize to `null` and leave the existing database value unchanged. Explicit blank strings (`""` or `"   "`) or blank category tags return `400 Bad Request`.
- Repositories run parameterized JPQL queries (`SELECT DISTINCT p FROM LendingDeskProfile p JOIN p.categories c WHERE LOWER(c) = LOWER(:tag)` and the same pattern for `EquipmentItem`) to match complete tags case-insensitively and return each matching record once.

## Verification

Import [postman/CampusEquipmentLending.postman_collection.json](postman/CampusEquipmentLending.postman_collection.json) into Postman (`{{baseUrl}}` = `http://localhost:8080`). It contains 23 requests: 11 under `/api/profiles` and 12 under `/api/listings`.

Verified locally against PostgreSQL:
- `POST /api/profiles` creates `Media Lab Lending Desk` (`201 Created`).
- Duplicate email (exact and mixed case like `MEDIA-DESK@example.test`) returns `409 Conflict`.
- Invalid profile input (missing fields, bad email, or blank tag) returns `400 Bad Request`.
- `GET /api/profiles`, `GET /api/profiles/1`, `PUT`, and `PATCH` return DTO responses; missing ID `999` returns `404`.
- `PATCH` updates a single field and ignores explicit `null` on another, leaving untouched fields unchanged.
- `GET /api/profiles/search?tag=MEDIA` matches, `?tag=nonexistent` returns `200 OK []`, and blank `?tag=` returns `400`.
- `POST /api/listings` creates `Camera CAM-014` under owner `1` (`201 Created`); unknown `ownerId: 999` returns `404`; invalid input returns `400`.
- `GET /api/listings`, `GET /api/listings/1`, `PUT`, `PATCH`, missing ID `999` (`404`), `?tag=CAMERA`, and `?tag=drone` (`[]`) return the expected responses.
- `GET /api/listings/by-owner/1` returns `Camera CAM-014`, and `/by-owner/999` returns `404`.
- Restarting the Spring Boot server preserves both records in PostgreSQL.
