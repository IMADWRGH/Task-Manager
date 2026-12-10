# Task Manager

A full-stack **Trello-style Kanban / task management** application. Organize work into
boards, columns (swimlanes), and cards; assign members, add labels and due dates, and
move cards around.

> Backend is feature-complete (auth, boards, swimlanes, cards, labels, role-based
> authorization). The Angular board UI is in progress — authentication works today.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-17-DD0031?logo=angular&logoColor=white)](https://angular.dev)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com)
[![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)](https://openjdk.org)

---

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Repository structure](#repository-structure)
- [Getting started](#getting-started)
- [Environment variables](#environment-variables)
- [API overview](#api-overview)
- [Security & roles](#security--roles)
- [Data model](#data-model)
- [Commands](#commands)
- [Roadmap](#roadmap)
- [Documentation](#documentation)
- [License](#license)

---

## Features

- **Authentication** — JWT access + refresh tokens, BCrypt password hashing, stateless API.
- **Boards** — create, rename, delete; each board auto-seeds `To Do / In Progress / Done`
  columns and default labels.
- **Swimlanes** — add, rename, reorder, delete columns.
- **Cards** — create, edit, move between columns, delete; assignees, labels, due dates.
- **Labels** — per-board labels with hex colors.
- **Authorization** — global roles (`ADMIN / MANAGER / USER`) and per-board roles
  (`OWNER / EDITOR / VIEWER`), with 403/404/409 semantics.
- **Admin** — ADMIN-only user management and env-driven bootstrap of the first admin.

---

## Tech stack

**Backend**
- Java 17, Spring Boot 3.4.3 (Web, Data JPA, Validation, Security)
- MySQL 8, Hibernate
- JJWT 0.12.3 (JWT), MapStruct 1.5.5, Lombok
- Maven wrapper included (`mvnw` / `mvnw.cmd`)

**Frontend**
- Angular 17 (standalone components, signals), Angular CLI 17
- Angular Material 17 + CDK (drag/drop ready)
- RxJS, SCSS

---

## Architecture

```
Angular SPA (localhost:4200)
  │  HttpClient  /api/*
  ▼
dev proxy (proxy.config.json)
  ▼
Spring Boot API (localhost:8080)
  │  JwtAuthenticationFilter → SecurityConfig → Controller
  │     → Service (@Transactional, role checks)
  │     → Repository (Spring Data JPA)
  ▼
MySQL 8 (task_manager)
```

The API is stateless: the client sends `Authorization: Bearer <accessToken>` and the
server reloads the user (and roles) from the DB on every request.

---

## Repository structure

```
Tack_Manager/
├── README.md               # this file
├── agent.md                # detailed engineering guide (architecture, API, conventions)
├── plan.txt                # product vision (real-time collaborative Kanban)
├── Task-Manager-BackEnd/   # Spring Boot REST API
│   ├── .env.example        # copy to .env and fill in
│   └── src/main/java/com/IMADWRGH/task_manager/
│       ├── config/         # SecurityConfig, AdminBootstrapRunner, .env loader
│       ├── controller/     # Auth, User, Admin, Board, Swimlane, Card, Label
│       ├── dto/            # request/response DTOs
│       ├── entities/       # User, Role, Board, BoardMembership, BoardRole, Swimlane, Card, Label
│       ├── exception/      # global handler + domain exceptions
│       ├── mapper/         # MapStruct mappers
│       ├── repository/     # Spring Data JPA repositories
│       ├── security/       # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
│       └── services/       # business logic
└── Task-Manager-FrontEnd/  # Angular SPA
    └── src/app/
        ├── core/           # layout (sidebar, header, footer)
        ├── features/       # account (login/register/profile), boards (list/detail)
        └── shared/         # models + services
```

---

## Getting started

### Prerequisites

- Java 17+
- Node.js 18+ and npm
- MySQL 8+
- Git

### 1. Backend

```bash
cd Task-Manager-BackEnd
```

Create the database (or let Hibernate create tables with `ddl-auto=update`):

```sql
CREATE DATABASE task_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Create your local env file:

```bash
cp .env.example .env
# then edit .env: DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET,
# optionally ADMIN_EMAIL + ADMIN_PASSWORD to seed an admin
```

Run:

```bash
./mvnw spring-boot:run      # macOS/Linux
.\mvnw.cmd spring-boot:run  # Windows PowerShell
```

API is available at `http://localhost:8080`.

### 2. Frontend

```bash
cd Task-Manager-FrontEnd
npm install
npm start
```

App runs at `http://localhost:4200` and proxies `/api` to the backend.

---

## Environment variables

The backend reads variables from the environment or a local `.env` file (auto-loaded at
startup). Real environment variables take precedence over `.env`.

| Variable | Default | Required | Description |
|---|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/task_manager` | no | JDBC URL |
| `DB_USERNAME` | `root` | no | Database user |
| `DB_PASSWORD` | — | **yes** | Database password |
| `JWT_SECRET` | *fallback in source* | recommended | HMAC signing key (≥ 32 bytes) |
| `ADMIN_EMAIL` | — | no | Promote/create this user as ADMIN on startup |
| `ADMIN_PASSWORD` | — | no | Used only if the admin user must be created |

> `.env` is git-ignored. Never commit real secrets. Rotate `JWT_SECRET` for production.

---

## API overview

Base path: `/api`. All routes require a Bearer token except `/api/auth/**`.

| Group | Endpoints |
|---|---|
| Auth | `POST /auth/register`, `POST /auth/login`, `POST /auth/refresh` |
| Users | `GET /users/me`, `PUT /users/me` |
| Boards | `GET/POST /boards`, `GET/PUT/DELETE /boards/{id}` |
| Board members | `GET/POST /boards/{id}/members`, `PUT/DELETE /boards/{id}/members/{userId}` |
| Swimlanes | `POST /boards/{id}/swimlanes`, `PUT/DELETE /swimlanes/{id}`, `PATCH /boards/{id}/swimlanes/reorder` |
| Cards | `POST /swimlanes/{id}/cards`, `PUT /cards/{id}`, `PATCH /cards/{id}/move`, `DELETE /cards/{id}` |
| Labels | `GET/POST /boards/{id}/labels`, `PUT/DELETE /boards/{id}/labels/{labelId}` |
| Admin | `GET /admin/users`, `PUT /admin/users/{id}/role`, `DELETE /admin/users/{id}` |

See [agent.md](./agent.md) for full request/response DTO details.

---

## Security & roles

**Global roles** (`app_user.role`): `ADMIN`, `MANAGER`, `USER` (default).
`ADMIN` can access `/api/admin/**` and bypasses board checks.

**Per-board roles** (`board_membership.role`):

| Capability | VIEWER | EDITOR | OWNER | ADMIN |
|---|:---:|:---:|:---:|:---:|
| View board / cards / labels | ✅ | ✅ | ✅ | ✅ |
| Create/edit/delete cards, columns, labels, move | ❌ | ✅ | ✅ | ✅ |
| Rename/delete board, manage members | ❌ | ❌ | ✅ | ✅ |

Status codes: **404** for non-members (hides existence), **403** for insufficient role,
**409** for conflicts (e.g. removing the last owner).

---

## Data model

```
User ──1:N── BoardMembership ──N:1── Board   (role: OWNER/EDITOR/VIEWER)
Board ──1:N── Swimlane        (ordered by position)
Swimlane ─1:N─ Card           (ordered by position)
Board ──1:N── Label
Card  ──M:N── Label            (card_labels)
User  ──1:N── Card (assignee)
```

---

## Commands

**Backend**
```bash
./mvnw clean package       # build + tests
./mvnw test                # tests
./mvnw spring-boot:run     # run
```

**Frontend**
```bash
npm start                  # dev server
npm run build              # production build
npm test                   # unit tests
```

---

## Roadmap

- [x] JWT authentication (register / login / refresh)
- [x] Boards, swimlanes, cards, labels CRUD
- [x] Global + per-board role-based authorization
- [ ] Board list/detail UI (in progress)
- [ ] Drag/drop cards with Angular CDK (`PATCH /cards/{id}/move` ready)
- [ ] Real-time collaboration (STOMP/WebSocket + Redis Pub/Sub)
- [ ] Event-sourced card history (undo/redo, audit trail)

---

## Documentation

- [`agent.md`](./agent.md) — comprehensive engineering guide (architecture, API reference,
  data model, conventions, known gaps).
- [`Task-Manager-FrontEnd/README.md`](./Task-Manager-FrontEnd/README.md) — Angular CLI notes.
- [`Task-Manager-BackEnd/HELP.md`](./Task-Manager-BackEnd/HELP.md) — Spring Boot references.

---

## License

Not specified yet. Add a `LICENSE` file before distributing.
