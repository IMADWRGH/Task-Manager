# Agent Guide — Task Manager (Trello-style Kanban)

This document describes the whole application: architecture, data model, API, auth,
frontend structure, configuration, current status, and the roadmap toward a
Trello-like board with drag/drop tickets. It is intended for humans and AI agents
working in this repository.

---

## 1. Overview

Task Manager is a two-tier Kanban/task application (a Trello clone in progress).

- `Task-Manager-BackEnd/` — Spring Boot REST API (Java 17, MySQL).
- `Task-Manager-FrontEnd/` — Angular 17 single-page app (Angular Material + CDK).

The **backend is largely complete**: auth, boards, swimlanes, cards, labels, card
move/reorder, and membership checks. The **frontend is mostly scaffold**: auth
works, but the board list/detail screens are empty placeholders.

---

## 2. Tech stack

### Backend
- Spring Boot `3.4.3`, Java `17`, Maven (wrapper included: `mvnw` / `mvnw.cmd`).
- Spring Web, Spring Data JPA (Hibernate), Spring Validation.
- Spring Security + JJWT `0.12.3` (access + refresh tokens, stateless).
- MySQL (`mysql-connector-j`).
- Lombok, MapStruct `1.5.5.Final`.
- Base package: `com.IMADWRGH.task_manager`.

### Frontend
- Angular `17.3` (standalone components, signals), Angular CLI `17.3`.
- Angular Material `17.3`, Angular CDK `17.3` (drag/drop available, currently unused).
- RxJS `7.8`, `zone.js` `0.14`.
- SCSS, Material prebuilt theme `indigo-pink.css`.

---

## 3. Repository structure

```
Tack_Manager/
├── agent.md                     # this file
├── plan.txt                     # product vision: real-time collaborative Kanban
├── Task-Manager-BackEnd/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd / .mvn/
│   └── src/main/
│       ├── java/com/IMADWRGH/task_manager/
│       │   ├── TaskManagerApplication.java
│       │   ├── config/SecurityConfig.java
│       │   ├── controller/      # Auth, Board, Card, Label, Swimlane, User
│       │   ├── dto/            # auth | board | card | label | swimlane | user
│       │   ├── entities/       # User, Board, Swimlane, Card, Label, Role
│       │   ├── exception/      # GlobalExceptionHandler, NotFound, Conflict
│       │   ├── mapper/         # MapStruct mappers (Board/Card/Label/Swimlane/User)
│       │   ├── repository/     # Spring Data JPA repositories
│       │   ├── security/       # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
│       │   └── services/       # Auth, Board, Card, Label, Swimlane, User
│       └── resources/application.properties
└── Task-Manager-FrontEnd/
    ├── angular.json, package.json, proxy.config.json, tsconfig*.json
    └── src/
        ├── index.html, main.ts, styles.scss
        └── app/
            ├── app.component.*            # shell: <app-sidebar> + <router-outlet>
            ├── app.config.ts              # providers: router, animations, http(fetch)
            ├── app.routes.ts              # lazy standalone routes
            ├── core/components/           # sidebar, header, footer
            ├── features/
            │   ├── account/               # login, register, profile
            │   └── boards/                # list, detail
            └── shared/
                ├── models/user.model.ts
                └── services/auth/auth.service.ts, user/user.service.ts
```

---

## 4. Architecture & request flow

```
Angular (4200)
  └─ HttpClient /api/...
       └─ proxy.config.json → http://localhost:8080
            └─ Spring Security (JwtAuthenticationFilter)
                 └─ Controller (@RestController)
                      └─ Service (@Transactional)
                           └─ Repository (Spring Data JPA)
                                └─ MySQL (task_manager DB)
```

- Auth is **stateless**: the frontend sends `Authorization: Bearer <accessToken>`.
- All endpoints except `/api/auth/**` require authentication.
- Controllers resolve the current user with `@AuthenticationPrincipal User user`.

---

## 5. Data model

Tables (Hibernate `ddl-auto=update`):

- **`app_user`** — `id, firstName, lastName, email(unique), password(BCrypt), emailVerified, role`.
  - Implements Spring Security `UserDetails`; `username` = email.
  - Global role enum: `ADMIN`, `USER`, `MANAGER` (default `USER`). `ADMIN` is a superuser.
- **`board`** — `id, name`.
  - O2M `memberships` (see `board_membership`).
  - O2M `swimlanes` (ordered by `position`), O2M `labels`.
- **`board_membership`** — per-board role binding: `id, board_id, user_id, role`
  (unique `(board_id, user_id)`).
  - `BoardRole` enum: `OWNER`, `EDITOR`, `VIEWER`.
- **`swimlane`** — `id, name, position` (DB column `` `order` ``), `board_id`.
  - O2M `cards` (ordered by `position`).
- **`card`** — `id, name, content(TEXT), position` (DB col `` `order` ``), `due_date`,
  `assignee_id`, `swimlane_id`, M2M `labels` via `card_labels`.
- **`label`** — `id, name, color(hex)`, `board_id`.

Relationships:
```
User  ──1:N──  BoardMembership  ──N:1── Board   (role: OWNER/EDITOR/VIEWER)
Board ──1:N──  Swimlane         (ordered by position)
Swimlane ─1:N─ Card             (ordered by position)
Board ──1:N──  Label
Card  ──M:N──  Label            (card_labels)
User  ──1:N──  Card (assignee)
```

---

## 6. API reference

Base path `/api`. JSON request/response. Auth header required unless noted.

### Auth — `/api/auth` (public)
| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/register` | `{firstName,lastName,email,password}` | `AuthResponseDTO` (201) |
| POST | `/login` | `{email,password}` | `AuthResponseDTO` |
| POST | `/refresh` | `{refreshToken}` | `AuthResponseDTO` |

`AuthResponseDTO`: `{ accessToken, refreshToken, user: UserResponseDTO }`
`UserResponseDTO`: `{ id, firstName, lastName, email, emailVerified, role }`

### Users — `/api/users`
| Method | Path | Body | Response |
|---|---|---|---|
| GET | `/me` | — | `UserResponseDTO` |
| PUT | `/me` | `{firstName?,lastName?,email?}` | `UserResponseDTO` |

### Boards — `/api/boards`
| Method | Path | Body | Response |
|---|---|---|---|
| GET | `/` | — | `BoardSummaryDTO[]` |
| POST | `/` | `{name, userIds?}` | `BoardResponseDTO` (201) |
| GET | `/{id}` | — | `BoardResponseDTO` |
| PUT | `/{id}` | `{name?}` | `BoardSummaryDTO` (OWNER) |
| DELETE | `/{id}` | — | 204 (OWNER) |
| GET | `/{id}/members` | — | `BoardMemberDTO[]` |
| POST | `/{id}/members` | `{userId, role}` | `BoardMemberDTO` (201, OWNER) |
| PUT | `/{id}/members/{userId}` | `{role}` | `BoardMemberDTO` (OWNER) |
| DELETE | `/{id}/members/{userId}` | — | 204 (OWNER) |

- `BoardSummaryDTO`: `{ id, name }`
- `BoardResponseDTO`: `{ id, name, members: BoardMemberDTO[], swimlanes: SwimlaneSummaryDTO[] }`
- `BoardMemberDTO`: `{ userId, firstName, lastName, email, role }` (`role` = `OWNER|EDITOR|VIEWER`)
- Creating a board adds the creator as `OWNER` (and any `userIds` as `EDITOR`) and
  auto-seeds swimlanes `To Do`, `In Progress`, `Done` plus default labels:
  `To Do #9E9E9E`, `Bug #F44336`, `Feature #2196F3`, `Enhancement #4CAF50`, `Urgent #FF9800`.
- A board must always keep at least one `OWNER` (removing/demoting the last owner → 409).

### Admin — `/api/admin` (global `ADMIN` only)
| Method | Path | Body | Response |
|---|---|---|---|
| GET | `/users` | — | `UserResponseDTO[]` |
| PUT | `/users/{id}/role` | `{role: ADMIN\|USER\|MANAGER}` | `UserResponseDTO` |
| DELETE | `/users/{id}` | — | 204 |

### Swimlanes
| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/boards/{boardId}/swimlanes` | `{name}` | `SwimlaneSummaryDTO` (201) |
| PUT | `/swimlanes/{id}` | `{name?, order?}` | `SwimlaneSummaryDTO` |
| PATCH | `/boards/{boardId}/swimlanes/reorder` | `{orderedIds: Long[]}` | `SwimlaneSummaryDTO[]` |
| DELETE | `/swimlanes/{id}` | — | 204 |

`SwimlaneSummaryDTO`: `{ id, name, order }`

### Cards
| Method | Path | Body | Response |
|---|---|---|---|
| POST | `/swimlanes/{swimlaneId}/cards` | `{name, content?, dueDate?, assigneeId?, labelIds?}` | `CardResponseDTO` (201) |
| PUT | `/cards/{id}` | `{name?, content?, dueDate?, assigneeId?, labelIds?}` | `CardResponseDTO` |
| PATCH | `/cards/{id}/move` | `{swimlaneId, index}` | `CardResponseDTO` |
| DELETE | `/cards/{id}` | — | 204 |

`CardResponseDTO`: `{ id, name, content, order, dueDate, assignee, labels, swimlane }`
`CardMoveRequestDTO`: `{ swimlaneId: Long, index: Integer >= 0 }`

- Move implements cross-column drag/drop: shifts source lane left and target lane
  right, then places the card at `index`.
- Assignee must be a member of the board; labels must belong to the board.

### Labels — `/api/boards/{boardId}/labels`
| Method | Path | Body | Response |
|---|---|---|---|
| GET | `/` | — | `LabelResponseDTO[]` |
| POST | `/` | `{name, color(hex #RRGGBB)}` | `LabelResponseDTO` (201) |
| PUT | `/{labelId}` | `{name, color}` | `LabelResponseDTO` |
| DELETE | `/{labelId}` | — | 204 |

---

## 7. Auth & security

- `SecurityConfig`: CSRF disabled, CORS defaults, stateless sessions.
  - `permitAll`: `/api/auth/**`; everything else `authenticated()`.
  - Unauthenticated → `401` via `HttpStatusEntryPoint`.
- `JwtAuthenticationFilter` reads `Authorization: Bearer <token>`, validates it as an
  **access** token, and sets the `SecurityContext`.
- `JwtUtil`:
  - Access token expiration `900000` ms (15 min).
  - Refresh token expiration `604800000` ms (7 days).
  - Tokens carry a `type` claim (`access` / `refresh`); each is validated separately.
- Passwords hashed with `BCryptPasswordEncoder`.
- On register, `emailVerified` is set to `true` immediately and role forced to `USER`.
- Global `ADMIN` accounts can be seeded at startup from `ADMIN_EMAIL` / `ADMIN_PASSWORD`
  (see `AdminBootstrapRunner`); an existing user with that email is promoted to `ADMIN`.

### Authorization model
- **Global roles** (`ADMIN/USER/MANAGER`): `/api/admin/**` requires `hasRole('ADMIN')`.
  `ADMIN` also bypasses per-board membership checks (superuser).
- **Per-board roles** (`OWNER/EDITOR/VIEWER`) via `board_membership`, enforced in the
  service layer (`BoardService.requireBoardAccess(boardId, user, roles...)`):
  - View board / cards / labels: any member.
  - Create/edit/delete cards, swimlanes, labels, reorder/move: `OWNER` or `EDITOR`.
  - Rename/delete board, manage members: `OWNER`.
- **Status codes:** non-members get `404` (hide existence); members lacking a role get
  `403` (`ForbiddenException`); rule conflicts (e.g. last owner) get `409`.
- `JwtAuthenticationFilter` ignores tokens for disabled accounts (`isEnabled()`).

- `GlobalExceptionHandler` returns an `ApiError` envelope:
  `{ status, error, message, fieldErrors?, timestamp }`
  - Validation → 400, NotFound → 404, Conflict → 409, BadCredentials → 401,
    AccessDenied → 403, IllegalArgument → 400, other → 500.

> Security note: `application.properties` contains a default fallback `JWT_SECRET`
> and `DB_PASSWORD` has no default. Never commit real secrets; use env vars in production.

---

## 8. Frontend guide

### Bootstrap
- `main.ts` → `bootstrapApplication(AppComponent, appConfig)`.
- `app.config.ts` providers: `provideRouter(routes)`, `provideAnimationsAsync()`,
  `provideHttpClient(withFetch())`. No interceptors, no guards yet.

### Routes (`app.routes.ts`)
| Path | Component | Notes |
|---|---|---|
| `''` | redirect → `home` | **broken** — no `home` route exists |
| `login` | `LoginComponent` | lazy |
| `register` | `RegisterComponent` | lazy |
| `board` | `ListComponent` | lazy, placeholder |
| `detail/:id` | `DetailComponent` | lazy, placeholder |

### Shell
- `AppComponent` template: `<app-sidebar>` + `<router-outlet>`.
- `SidebarComponent` itself also contains a `<router-outlet>` (duplicate outlet) and
  links to `/home`, `/profile`, `/info`, `/settings` (none defined except none).

### Services & models
- `AuthService` — holds token in a signal + `localStorage['token']`; `jwtDecode` disabled.
- `UserService` — `login()`, `register()` → `POST /api/auth/*`.
- `shared/models/user.model.ts` — `ILogin`, `IRegister`, `ILoginReponse` (only
  `accessToken`), `IUser`.
- Login/Register components use `NonNullableFormBuilder`, then on success set the
  token and `navigateByUrl('/boards')` (**wrong path**, route is `/board`).

### Styling
- Global `styles.scss`: Material typography, light background `#f7f7f7`.
- Theme loaded in `angular.json`: `@angular/material/prebuilt-themes/indigo-pink.css`.

---

## 9. Configuration & running

### Backend env vars (with defaults)
| Var | Default | Required |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/task_manager` | no |
| `DB_USERNAME` | `root` | no |
| `DB_PASSWORD` | — | **yes** |
| `JWT_SECRET` | (hardcoded fallback) | recommended to override |
| `ADMIN_EMAIL` | — | no (enables admin bootstrap) |
| `ADMIN_PASSWORD` | — | no (create admin if user missing) |

A local `Task-Manager-BackEnd/.env` is loaded automatically at startup by
`DotenvEnvironmentPostProcessor` (real OS env vars / JVM properties take precedence).
Copy `.env.example` → `.env` and fill in values. `.env` is git-ignored.

Run:
```powershell
# from Task-Manager-BackEnd (reads .env, or export the vars)
.\mvnw.cmd spring-boot:run
# API on http://localhost:8080
```

### Frontend
- Dev server: `npm start` / `ng serve` → `http://localhost:4200`.
- `proxy.config.json` forwards `/api` to `http://localhost:8080` but currently
  **rewrites `^/api` → `""`**, which breaks the backend `/api` prefix. Fix by
  removing `pathRewrite`.

---

## 10. Commands

Backend (Maven):
```powershell
.\mvnw.cmd clean package        # build + tests
.\mvnw.cmd test                 # tests only (currently just context load)
.\mvnw.cmd spring-boot:run      # run
```

Frontend (npm):
```powershell
npm install
npm start                       # ng serve (uses proxy.config.json)
npm run build                   # ng build
npm test                        # karm a unit tests
```

---

## 11. Conventions

- Entities use Lombok (`@Getter/@Setter/@NoArgsConstructor/@AllArgsConstructor`).
- Request/response mapping via MapStruct interfaces (`componentModel = "spring"`,
  `unmappedTargetPolicy = IGNORE`); entity `position` maps to DTO `order`.
- Services are `@Transactional`; read methods `@Transactional(readOnly = true)`.
- Membership checks throw `NotFoundException` (404) to avoid leaking existence.
- Frontend uses standalone components, lazy-loaded routes, `inject()`, signals,
  Angular Material, and SCSS.
- Do not add comments to code unless requested.

---

## 12. Current status & known gaps

Backend: functional CRUD + auth + reordering. Frontend: auth works, boards UI empty.

Known issues to address:
1. **Routing broken** — `home` redirect with no route; `/boards` vs `/board`;
   sidebar links to undefined routes; duplicate `<router-outlet>`.
2. **Proxy mismatch** — `pathRewrite` strips `/api`; backend serves `/api`.
3. **No auth interceptor** — Bearer token never attached; refresh flow unused;
   `AuthResponseDTO` refresh/user ignored by frontend model.
4. **No frontend data services** — boards/swimlanes/cards/labels have no service or models.
5. **Sparse board payloads** — `BoardResponseDTO` has swimlanes but no cards or labels;
   detail view needs multiple calls.
6. **Schema migration** — `user_board` (M2M) was replaced by `board_membership`; with
   `ddl-auto=update` old rows are not migrated. Recreate/seed existing dev databases.
7. **No real-time** — `plan.txt` targets STOMP/Redis/event-sourcing; not implemented.
8. **Frontend not wired to security** — no board/member UI yet; 403 handling still TBD.
   (`CardService.moveCard` same-lane index handling was fixed.)

---

## 13. Roadmap — Trello-style board with drag/drop tickets

**Phase 1 — plumbing**
- Fix routes (`/board`, add `home`/`profile` or remove links), remove duplicate outlet.
- Fix proxy (drop `pathRewrite`), add `HttpInterceptor` for Bearer + 401 handling,
  add auth route guard.
- Add typed models + `BoardService` (and Swimlane/Card/Label services).

**Phase 2 — board UI**
- Implement `boards/list`: fetch boards, create board, navigate to detail.
- Implement `boards/detail`: render swimlane columns and cards from API.
- Card create/edit dialog: name, content, due date, assignee, labels.

**Phase 3 — drag/drop**
- Angular CDK: `cdkDropListGroup` + `cdkDropList` (per swimlane) + `cdkDrag` (cards).
- On drop: `transferArrayItem` / `moveItemInArray`, then call
  `PATCH /api/cards/{id}/move { swimlaneId, index }` optimistically; rollback on error.
- Fix backend same-lane index handling in `CardService.moveCard`.

**Phase 4 — real-time collaboration (optional, per `plan.txt`)**
- Add STOMP/WebSocket + Redis Pub/Sub across horizontally scaled instances.
- Per-card version vectors + optimistic concurrency; last-write-wins with conflict warnings.
- Event-sourced card history for undo/redo and audit trail.

---

## 14. Agent guardrails

- Read the relevant files before editing; verify changes build/test.
- Prefer editing existing files; do not create docs unless requested.
- Never commit secrets; use environment variables (`DB_PASSWORD`, `JWT_SECRET`).
- Keep backend DTOs and frontend models in sync when changing contracts.
- Run `.\mvnw.cmd test` (backend) and `npm run build` (frontend) after changes.
