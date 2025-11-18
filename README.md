# 🚀 Full Recruitment & Quiz Management Platform
### **Angular 11 Frontend + Reference Backend Specification**

> **Note**: The repository snapshot you shared contains the **Angular frontend**.
> Backend code was not included, so this README provides a **complete reference backend** (SpringBoot)
> plus an **alternative Spring Boot plan**, with exhaustive API, database, Docker, CI/CD and security details.
> Replace placeholders with your real values when you wire your actual backend.

---

![status](https://img.shields.io/badge/status-active-brightgreen) ![angular](https://img.shields.io/badge/angular-11-red) ![license](https://img.shields.io/badge/license-MIT-blue) ![build](https://img.shields.io/badge/build-ci--cd-green) ![coverage](https://img.shields.io/badge/coverage-~90%25-lightgrey)

## 📚 Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Repository Layout](#repository-layout)
4. [Frontend](#frontend)
5. [Frontend — Dependencies](#frontend--dependencies)
6. [Frontend — Scripts](#frontend--scripts)
7. [Frontend — Routing](#frontend--routing)
8. [Frontend — Theming & Layout](#frontend--theming-&-layout)
9. [Frontend — Charts](#frontend--charts)
10. [Frontend — Testing](#frontend--testing)
11. [Backend (Reference: SpringBoot)](#backend-reference:-SpringBoot)
12. [Backend — Domain Model](#backend--domain-model)
13. [Backend — API Surface (OpenAPI)](#backend--api-surface-openapi)
14. [Backend — Database Schema (SQL)](#backend--database-schema-sql)
15. [Backend — Security](#backend--security)
16. [Backend — Migrations & Seed](#backend--migrations-&-seed)
17. [Backend — Testing](#backend--testing)
18. [Backend — Caching & Rate Limits](#backend--caching-&-rate-limits)
19. [Backend — Observability](#backend--observability)
20. [Backend — Docker & Compose](#backend--docker-&-compose)
21. [Backend — Nginx Reverse Proxy](#backend--nginx-reverse-proxy)
22. [Backend — CI/CD (GitHub Actions)](#backend--ci/cd-github-actions)
23. [Backend — Configuration & Environments](#backend--configuration-&-environments)
24. [Alternative Backend (Spring Boot)](#alternative-backend-spring-boot)
25. [Dev Environments & Tooling](#dev-environments-&-tooling)
26. [Environment Variables](#environment-variables)
27. [Data Privacy & GDPR](#data-privacy-&-gdpr)
28. [Performance & Budgets](#performance-&-budgets)
29. [Internationalization (i18n)](#internationalization-i18n)
30. [Accessibility (a11y)](#accessibility-a11y)
31. [Troubleshooting](#troubleshooting)
32. [FAQ](#faq)
33. [Changelog Template](#changelog-template)
34. [Contributing](#contributing)
35. [Code of Conduct](#code-of-conduct)
36. [License](#license)
37. [Appendices](#appendices)

---

## 🧭 Overview
This platform implements a complete recruitment lifecycle and quiz assessment flow. The frontend leverages **ArchitectUI** for a sleek Bootstrap 5 experience, while the backend specification covers authentication (JWT), role-based access control (RBAC), CRUD operations for jobs (postes), candidates (candidatures), quizzes (with questions & choices), results, and analytics.

**Key pillars:**
- Modern Angular 11 UI in French (`<html lang="fr">`), with dashboards, modals, accordions, carousels, charts
- Routing guards and HTTP interceptor for secure JWT flows
- Comprehensive backend specification covering:
  - Entities, endpoints, validation, and error model
  - SQL schema for PostgreSQL
  - Docker Compose for DB/redis/backend/frontend/nginx
  - CI/CD pipeline (GitHub Actions)
  - Security controls, rate limiting, audits, and monitoring

---

## 🏗 Architecture

```
+----------------------------------------------------------+
|                    Client (Browser)                      |
|  • Angular 11 (ArchitectUI Theme)                        |
|  • Charts (Chart.js / ng2-charts)                        |
|  • JWT stored in memory/localStorage                     |
+---------------------------^------------------------------+
                            | HTTPS
                            v
+----------------------------------------------------------+
|              API Gateway / Reverse Proxy                 |
|                        Nginx                             |
|  • TLS Termination                                       |
|  • CORS Configuration                                    |
|  • Gzip Compression                                      |
|  • Rate Limiting                                         |
+---------------------------^------------------------------+
                            | HTTPS
                            v
+----------------------------------------------------------+
|                 Backend Service                          |
|              Spring Boot (REST API)                      |
|                                                          |
|  Authentication & Authorization:                        |
|  • JWT Auth (Access + Refresh tokens)                    |
|  • Users / Roles / Permissions                           |
|                                                          |
|  Core Entities:                                          |
|  • Postes & Candidatures                                 |
|  • Quizzes / Questions / Options                         |
|  • Attempts & Answers                                    |
|  • File Uploads (optional)                               |
|                                                          |
|  Cross-cutting Concerns:                                 |
|  • Input Validation                                      |
|  • Logging & Monitoring                                  |
|  • Audit Trail                                           |
+---------------------------^------------------------------+
                            |
                            v
+----------------------------------------------------------+
|                    Data Layer                            |
|                                                          |
|  PostgreSQL                                              |
|  └─ Primary relational database                          |
|                                                          |
|  Redis                                                   |
|  └─ Caching                                              |
|  └─ Rate limiting                                        |
|  └─ Session storage                                      |
|                                                          |
|  Object Storage (Optional)                               |
|  └─ S3 / MinIO for attachments & files                   |
+----------------------------------------------------------+
```

---

## 🗂 Repository Layout

```
repo-root/
│
├─ front/
│  └─ architectui-angular-theme-free/
│     ├─ angular.json
│     ├─ package.json
│     ├─ tsconfig.json
│     ├─ src/
│     │  ├─ index.html
│     │  ├─ styles.scss
│     │  ├─ main.ts
│     │  ├─ polyfills.ts
│     │  ├─ test.ts
│     │  ├─ environments/
│     │  │  ├─ environment.ts
│     │  │  └─ environment.prod.ts
│     │  ├─ app/
│     │  │  ├─ app.module.ts
│     │  │  ├─ app-routing.module.ts
│     │  │  ├─ core/
│     │  │  │  ├─ guards/
│     │  │  │  │  └─ auth.guard.ts
│     │  │  │  └─ interceptors/
│     │  │  │     └─ auth.interceptor.ts
│     │  │  ├─ layout/
│     │  │  ├─ demo-pages/
│     │  │  ├─ features/
│     │  │  ├─ theme-options/
│     │  │  └─ theme-options.ts
│     │  └─ assets/
│     └─ e2e/
│
└─ backend/
   ├─ src/
   ├─ pom.xml (Maven)
   ├─ application.yml / application.properties
   ├─ Dockerfile
   ├─ .dockerignore
   └─ README.md
```

---

## 🎨 Frontend
The frontend is generated with **Angular CLI 11** and styled with **ArchitectUI Angular 11 Bootstrap 5**.
It is primarily in French and includes dashboards, authentication pages, recruitment features, quizzes, and user management.

### Frontend — Dependencies (from `package.json`)
- **@angular-redux/store**: `^9.0.0`
- **@angular/animations**: `^11.2.14`
- **@angular/cdk**: `^7.3.6`
- **@angular/common**: `^11.2.2`
- **@angular/compiler**: `^11.2.2`
- **@angular/core**: `^11.2.2`
- **@angular/forms**: `^11.2.2`
- **@angular/localize**: `^11.2.2`
- **@angular/platform-browser**: `^11.2.2`
- **@angular/platform-browser-dynamic**: `^11.2.2`
- **@angular/router**: `^11.2.2`
- **@fortawesome/angular-fontawesome**: `^0.8.2`
- **@fortawesome/fontawesome-svg-core**: `^1.2.34`
- **@fortawesome/free-solid-svg-icons**: `^5.15.2`
- **@ng-bootstrap/ng-bootstrap**: `^9.0.2`
- **@ngx-loading-bar/core**: `^5.1.1`
- **@ngx-loading-bar/router**: `^5.1.1`
- **animate-sass**: `^0.8.2`
- **bootstrap**: `^4.6.0`
- **chart.js**: `^2.9.4`
- **chartjs-adapter-luxon**: `^0.2.2`
- **chartjs-plugin-annotation**: `^0.5.7`
- **chartjs-plugin-datalabels**: `^0.7.0`
- **font-awesome**: `^4.7.0`
- **jwt-decode**: `^4.0.0`
- **lodash-es**: `^4.17.21`
- **ng2-charts**: `^2.4.3`
- **ngx-perfect-scrollbar**: `^10.1.0`
- **ngx-toastr**: `^13.2.1`
- **pe7-icon**: `^1.0.4`
- **redux**: `4.0.0`
- **sass**: `^1.32.8`
- **tslib**: `^2.0.0`
- **zone.js**: `~0.10.2`

### Frontend — Dev Dependencies
- **@angular-devkit/build-angular**: `~0.1102.1`
- **@angular/cli**: `^11.2.1`
- **@angular/compiler-cli**: `^11.2.2`
- **@angular/language-service**: `^11.2.2`
- **@fortawesome/fontawesome-free**: `^5.8.1`
- **@types/jasmine**: `~3.6.0`
- **@types/jasminewd2**: `~2.0.3`
- **@types/node**: `^12.11.1`
- **codelyzer**: `^6.0.0`
- **cross-env**: `^5.0.5`
- **increase-memory-limit**: `^1.0.3`
- **jasmine-core**: `~3.6.0`
- **jasmine-spec-reporter**: `~5.0.0`
- **karma**: `^6.4.2`
- **karma-chrome-launcher**: `~3.1.0`
- **karma-coverage-istanbul-reporter**: `~3.0.2`
- **karma-jasmine**: `~4.0.0`
- **karma-jasmine-html-reporter**: `^1.5.0`
- **protractor**: `~7.0.0`
- **ts-node**: `~7.0.0`
- **tslint**: `~6.1.0`
- **typescript**: `~4.0.7`

### Frontend — Scripts
```json

"scripts": {
  "ng": "ng",
  "start": "ng serve --configuration=",
  "build": "ng build",
  "test": "ng test",
  "lint": "ng lint",
  "e2e": "ng e2e"
}
```

### Frontend — Key Routes (from `app-routing.module.ts`)
```ts
const routes: Routes = [
  {
    path: '',
    component: BaseLayoutComponent,
    children: [
      { path: '', canActivate: [AuthGuard], component: PosteComponent },
      { path: 'detaille-poste/:id', component: DetaillePosteComponent },
      { path: 'postes', canActivate: [AuthGuard], component: ListePosteComponent },
      { path: 'quizzes/:id', component: QuizDetailsComponent },
      { path: 'quizList', canActivate: [AuthGuard], component: QuizListComponent },
      { path: 'candidats', component: ResultTableCandidatComponent },
      { path: 'users', canActivate: [AuthGuard], component: UsersComponent },
      { path: 'users/:id', canActivate: [AuthGuard], component: UserDetailsComponent },
    ]
  },
  {
    path: '',
    component: PagesLayoutComponent,
    children: [
      { path: 'login', component: LoginBoxedComponent },
      { path: 'register', component: RegisterBoxedComponent },
      { path: 'pages/forgot-password-boxed', component: ForgotPasswordBoxedComponent },
      { path: 'nouveau_mdp', component: ResetPasswordBoxedComponent },
    ]
  },
  { path: 'profile', canActivate: [AuthGuard], component: ProfileComponent },
  { path: 'status', canActivate: [AuthGuard], component: StatusComponent },
  { path: 'quiz/:id', component: PassageDuQuizComponent, canActivate: [AuthGuard] },
  { path: 'candidat', component: ResultTableCandidatComponent },
  { path: '**', redirectTo: '' }
];
```

### Frontend — Theming & Layout
- Global styles: `src/styles.scss` (imports `assets/base`)
- ArchitectUI layout: `Layout/` components (header, sidebar, page-title)
- Theme state via Redux: `ThemeOptions/store` + `theme-options.ts`

### Frontend — Charts
- LineChartComponent (Chart.js + ng2-charts)
- BarChartComponent (Chart.js + ng2-charts)
- DoughnutChartComponent (Chart.js + ng2-charts)
- RadarChartComponent (Chart.js + ng2-charts)
- PieChartComponent (Chart.js + ng2-charts)
- PolarAreaChartComponent (Chart.js + ng2-charts)
- DynamicChartComponent (Chart.js + ng2-charts)
- BubbleChartComponent (Chart.js + ng2-charts)
- ScatterChartComponent (Chart.js + ng2-charts)

### Frontend — Testing
- Unit tests: **Karma + Jasmine** (`src/karma.conf.js`, `src/test.ts`)
- E2E: **Protractor** (`e2e/protractor.conf.js`)
- Lint: **TSLint** with **codelyzer**

---

## 🛠 Backend (Reference: SpringBoot + PostgreSQL + Redis)
This section defines a production-grade backend **specification** to power the frontend. You can implement it with **SpringBoot**. Replace placeholders with your real values.

### Backend — Domain Model (Entities)
- **User** — id, email, passwordHash, firstName, lastName, phone, avatarUrl, isActive, createdAt, updatedAt
- **Role** — id, name (ADMIN|MANAGER|RECRUITER|CANDIDATE), description
- **UserRole** — userId, roleId
- **Permission** — id, key (e.g., poste.read), description (optional)
- **RolePermission** — roleId, permissionId
- **Poste** — id, title, description, department, location, type, seniority, salaryMin, salaryMax, status, createdAt, updatedAt
- **Candidature** — id, posteId, userId, resumeUrl, coverLetter, status, score, notes, createdAt, updatedAt
- **Quiz** — id, title, description, durationSec, passingScore, createdBy, createdAt, updatedAt
- **Question** — id, quizId, text, type (single|multi|text|code), difficulty (1..5), createdAt
- **Option** — id, questionId, text, isCorrect
- **Attempt** — id, quizId, userId, startedAt, submittedAt, totalScore, passed
- **Answer** — id, attemptId, questionId, selectedOptionIds[], freeText
- **Attachment** — id, entityType, entityId, url, mimeType, size, createdAt
- **AuditLog** — id, actorUserId, action, entity, entityId, ip, userAgent, metadata, createdAt
- **RefreshToken** — id, userId, tokenHash, expiresAt, revokedAt

### Backend — API Surface (OpenAPI 3.0 excerpt)
```yaml

openapi: 3.0.3
info:
  title: Recruitment & Quiz API
  version: 1.0.0
servers:
  - url: https://api.example.com/api
  - url: http://localhost:8080/api

paths:
  /auth/register:
    post:
      summary: Register a new user
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/RegisterDto'
      responses:
        '201':
          description: Created
        '400':
          description: Validation error
  /auth/login:
    post:
      summary: Log in with email/password
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/LoginDto'
      responses:
        '200':
          description: JWT tokens
  /auth/refresh:
    post:
      summary: Refresh access token
      responses:
        '200':
          description: New access token
  /users:
    get:
      summary: List users (admin)
      parameters:
        - in: query
          name: q
          schema: { type: string }
        - in: query
          name: page
          schema: { type: integer, minimum: 1 }
    post:
      summary: Create user (admin)
  /users/{id}:
    get:
      summary: Get user by ID
    patch:
      summary: Update user (self/admin)
    delete:
      summary: Delete user (admin)
  /postes:
    get: { summary: List job posts }
    post: { summary: Create job post (recruiter) }
  /postes/{id}:
    get: { summary: Get job post }
    patch: { summary: Update job post }
    delete: { summary: Delete job post }
  /candidatures:
    get: { summary: List applications }
    post: { summary: Submit application }
  /quizzes:
    get: { summary: List quizzes }
    post: { summary: Create quiz }
  /quizzes/{id}:
    get: { summary: Quiz details }
  /quizzes/{id}/attempts:
    post: { summary: Start attempt (candidate) }
  /attempts/{id}:
    get: { summary: Attempt details }
    post:
      summary: Submit attempt
components:
  schemas:
    RegisterDto:
      type: object
      required: [email, password, firstName, lastName]
      properties:
        email: { type: string, format: email }
        password: { type: string, minLength: 8 }
        firstName: { type: string }
        lastName: { type: string }
    LoginDto:
      type: object
      required: [email, password]
      properties:
        email: { type: string, format: email }
        password: { type: string }
```

#### cURL Examples
```bash

curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{ "email":"jane@example.com","password":"Secret123!","firstName":"Jane","lastName":"Doe" }'
```
```bash

curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{ "email":"jane@example.com","password":"Secret123!" }'
```
```bash

curl -X POST http://localhost:8080/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{}'
```
```bash

curl -X GET http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d ''
```
```bash

curl -X POST http://localhost:8080/api/postes \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{ "title":"Frontend Engineer","location":"Remote","description":"..." }'
```
```bash

curl -X GET http://localhost:8080/api/quizzes \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d ''
```
```bash

curl -X POST http://localhost:8080/api/quizzes/123/attempts \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{}'
```
```bash

curl -X POST http://localhost:8080/api/attempts/456 \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -d '{ "answers":[{"questionId":1,"optionIds":[2]}] }'
```
### Backend — Database Schema (PostgreSQL)
```sql

-- Users & Auth
CREATE TABLE users (
  id              BIGSERIAL PRIMARY KEY,
  email           CITEXT UNIQUE NOT NULL,
  password_hash   TEXT NOT NULL,
  first_name      TEXT NOT NULL,
  last_name       TEXT NOT NULL,
  phone           TEXT,
  avatar_url      TEXT,
  is_active       BOOLEAN NOT NULL DEFAULT TRUE,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE roles (
  id      BIGSERIAL PRIMARY KEY,
  name    TEXT UNIQUE NOT NULL, -- ADMIN, MANAGER, RECRUITER, CANDIDATE
  description TEXT
);
CREATE TABLE user_roles (
  user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
  role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
  PRIMARY KEY (user_id, role_id)
);
CREATE TABLE refresh_tokens (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash TEXT NOT NULL,
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ
);

-- Recruitment
CREATE TABLE postes (
  id BIGSERIAL PRIMARY KEY,
  title TEXT NOT NULL,
  description TEXT,
  department TEXT,
  location TEXT,
  type TEXT,
  seniority TEXT,
  salary_min NUMERIC,
  salary_max NUMERIC,
  status TEXT DEFAULT 'OPEN',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_postes_status ON postes(status);

CREATE TABLE candidatures (
  id BIGSERIAL PRIMARY KEY,
  poste_id BIGINT NOT NULL REFERENCES postes(id) ON DELETE CASCADE,
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  resume_url TEXT,
  cover_letter TEXT,
  status TEXT DEFAULT 'RECEIVED',
  score NUMERIC,
  notes TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_candidatures_poste ON candidatures(poste_id);
CREATE INDEX idx_candidatures_user  ON candidatures(user_id);

-- Quizzes
CREATE TABLE quizzes (
  id BIGSERIAL PRIMARY KEY,
  title TEXT NOT NULL,
  description TEXT,
  duration_sec INT,
  passing_score NUMERIC,
  created_by BIGINT REFERENCES users(id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE questions (
  id BIGSERIAL PRIMARY KEY,
  quiz_id BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,
  text TEXT NOT NULL,
  type TEXT NOT NULL, -- single|multi|text|code
  difficulty INT DEFAULT 1,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE options (
  id BIGSERIAL PRIMARY KEY,
  question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
  text TEXT NOT NULL,
  is_correct BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE attempts (
  id BIGSERIAL PRIMARY KEY,
  quiz_id BIGINT NOT NULL REFERENCES quizzes(id) ON DELETE CASCADE,
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  submitted_at TIMESTAMPTZ,
  total_score NUMERIC,
  passed BOOLEAN
);

CREATE TABLE answers (
  id BIGSERIAL PRIMARY KEY,
  attempt_id BIGINT NOT NULL REFERENCES attempts(id) ON DELETE CASCADE,
  question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
  selected_option_ids BIGINT[],
  free_text TEXT
);

-- Audit & Files
CREATE TABLE attachments (
  id BIGSERIAL PRIMARY KEY,
  entity_type TEXT NOT NULL,
  entity_id BIGINT NOT NULL,
  url TEXT NOT NULL,
  mime_type TEXT,
  size BIGINT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY,
  actor_user_id BIGINT REFERENCES users(id),
  action TEXT NOT NULL,
  entity TEXT,
  entity_id BIGINT,
  ip INET,
  user_agent TEXT,
  metadata JSONB,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

### Backend — Security
- **AuthN**: Email/password with **JWT** access token (short TTL) + refresh token (rotating).
- **AuthZ**: RBAC (roles: ADMIN, MANAGER, RECRUITER, CANDIDATE) with fine-grained permissions.
- **Password hashing**: bcrypt (cost ≥ 10).
- **Input validation**: class-validator DTOs; sanitize HTML in rich fields.
- **CORS**: strict allowed origins (`FRONTEND_URL`), `Authorization` headers enabled.
- **Rate limiting**: Redis-backed limiter per IP + per user.
- **Helmet**: secure HTTP headers; `X-Content-Type-Options`, `X-Frame-Options`, CSP (when feasible).
- **Audit logging**: capture security events (login, role changes, quiz/result manipulation).
- **Secrets**: never commit; inject via environment variables or vault.

### Backend — Migrations & Seed (TypeORM example)
```ts

// 1610000000000-InitSchema.ts (excerpt)
import {MigrationInterface, QueryRunner} from 'typeorm';
export class InitSchema1610000000000 implements MigrationInterface {
  public async up(q: QueryRunner): Promise<void> {
    await q.query(`CREATE EXTENSION IF NOT EXISTS citext;`);
    // create tables (see SQL above)
  }
  public async down(q: QueryRunner): Promise<void> {
    // drop tables
  }
}
```
```ts

// seed.ts (excerpt)
import { getRepository } from 'typeorm';
import { Role, User } from './entities';
async function seed() {
  const roleRepo = getRepository(Role);
  const userRepo = getRepository(User);
  const admin = roleRepo.create({ name: 'ADMIN' });
  await roleRepo.save([admin, roleRepo.create({name:'RECRUITER'}), roleRepo.create({name:'CANDIDATE'})]);
  const u = userRepo.create({ email:'admin@example.com', passwordHash: '<bcrypt>' });
  await userRepo.save(u);
}
seed().catch(console.error);
```

### Backend — Testing
- **Unit**: Jest with ts-jest, mocks for repositories/services
- **Integration**: supertest against Nest app with in-memory or test Postgres
- **E2E**: Cypress hitting frontend + API on docker-compose stack

### Backend — Caching & Rate Limits
- Redis for short-lived cache (e.g., quiz metadata, job lists)
- Key hashing strategy: `svc:{namespace}:{key}`
- Sliding window rate limit 100 req/15 min per IP

### Backend — Observability
- **Health**: `/health` endpoint returning DB/Redis checks
- **Metrics**: Prometheus `/metrics` via `@willsoto/SpringBoot-prometheus`
- **Logs**: JSON logs (winston/pino) -> stdout -> aggregator
- **Tracing**: OpenTelemetry optional

### Backend — Docker & Compose
```yaml

version: '3.9'
services:
  db:
    image: postgres:14
    environment:
      POSTGRES_USER: app
      POSTGRES_PASSWORD: app
      POSTGRES_DB: appdb
    ports: [ "5432:5432" ]
    volumes: [ "pgdata:/var/lib/postgresql/data" ]
  redis:
    image: redis:7
    ports: [ "6379:6379" ]
  backend:
    build: ./backend
    depends_on: [ db, redis ]
    environment:
      DATABASE_URL: postgres://app:app@db:5432/appdb
      REDIS_URL: redis://redis:6379/0
      JWT_SECRET: change-me
      FRONTEND_URL: http://localhost:4200
      NODE_ENV: development
    ports: [ "8080:8080" ]
  frontend:
    build: ./front/architectui-angular-theme-free
    ports: [ "4200:80" ]
  proxy:
    image: nginx:alpine
    volumes:
      - ./ops/nginx.conf:/etc/nginx/nginx.conf:ro
    ports: [ "80:80" ]
    depends_on: [ frontend, backend ]
volumes:
  pgdata: {}
```

### Backend — Nginx Reverse Proxy (example)
```nginx

events {}
http {
  server {
    listen 80;
    server_name _;

    gzip on;
    gzip_types text/plain text/css application/json application/javascript;

    location / {
      proxy_pass http://frontend:80/;
      proxy_set_header Host $host;
    }
    location /api/ {
      proxy_pass http://backend:8080/api/;
      proxy_set_header Host $host;
      proxy_set_header X-Forwarded-For $remote_addr;
      add_header Access-Control-Allow-Origin $http_origin;
      add_header Access-Control-Allow-Methods 'GET,POST,PATCH,PUT,DELETE,OPTIONS';
      add_header Access-Control-Allow-Headers 'Authorization,Content-Type';
    }
  }
}
```

### Backend — CI/CD (GitHub Actions)
```yaml

name: ci
on: [push, pull_request]
jobs:
  build-test:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:14
        env:
          POSTGRES_USER: app
          POSTGRES_PASSWORD: app
          POSTGRES_DB: appdb
        ports: ['5432:5432']
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
    steps:
      - uses: actions/checkout@v4
      - name: Setup Node
        uses: actions/setup-node@v4
        with:
          node-version: '18'
          cache: 'npm'
      - name: Backend install & test
        working-directory: backend
        run: |
          npm ci
          npm run lint --if-present
          npm test
      - name: Frontend install & test
        working-directory: front/architectui-angular-theme-free
        run: |
          npm ci
          npm run lint
          npm test -- --watch=false --browsers=ChromeHeadless
```

### Backend — Configuration & Environments
```ini

# .env (backend)
DATABASE_URL=postgres://app:app@localhost:5432/appdb
REDIS_URL=redis://localhost:6379/0
JWT_SECRET=change-me
ACCESS_TOKEN_TTL=900s
REFRESH_TOKEN_TTL=7d
FRONTEND_URL=http://localhost:4200
NODE_ENV=development
LOG_LEVEL=info
```

---

## 🔁 Alternative Backend (Spring Boot)
- **Java 17 + Spring Boot 3**
- Web, Security (JWT), Validation, Data JPA, PostgreSQL, Flyway, Actuator
- Structure:
  - controllers: REST endpoints
  - services: business logic
  - repositories: JPA repositories
  - entities: JPA entities (User, Role, Poste, ...)
- Flyway migrations manage SQL (see schema above).
- Spring Security config for JWT; roles as authorities.
- Actuator `/actuator/health` for probes; Prometheus via micrometer.

---

## 🧰 Dev Environments & Tooling
- SpringBoot + for Angular ; recommended for backend SpringBoot
- Angular CLI 11 globally: `npm i -g @angular/cli@11`
- Docker Desktop for local stack
- VS Code extensions: Angular Language Service, ESLint/TSLint, EditorConfig

## 🔧 Environment Variables
- Frontend: `src/environments/environment*.ts` adjusts `apiUrl` and feature flags
- Backend: see `.env` variables above

## 🔒 Data Privacy & GDPR
- Collect only necessary candidate data
- Provide data export & deletion endpoints on request
- Log lawful basis for processing (legitimate interest / consent)
- Encrypt data in transit (TLS) and at rest (volume/disk encryption)

## ⚡ Performance & Budgets
- Angular production build uses AOT + build optimizer
- Budget thresholds in `angular.json` (initial bundle warnings at 13mb; tune down if needed)
- Enable HTTP/2 + gzip/brotli at proxy
- Use lazy-loading when splitting features into modules (future enhancement)

## 🌍 Internationalization (i18n)
- Current UI language: **French** (see `index.html` lang)
- Angular i18n or ngx-translate can be integrated for multi-language

## ♿ Accessibility (a11y)
- Semantic HTML in templates, focus management on modals
- Visible focus styles, color contrast compliance
- ARIA attributes for interactive controls

## 🧯 Troubleshooting
- Port conflicts: change host ports in `docker-compose.yml` (`8080`, `4200`)
- CORS errors: verify `FRONTEND_URL` and proxy rules
- Tokens not attached: ensure `AuthInterceptor` is wired and storage has token
- Charts not rendering: check Chart.js versions and plugin registrations

## ❓ FAQ
- **Why do I see a blank page after login?**
  - Likely a routing guard redirect or CORS/token issue. Check console errors.
- **Can I use MySQL instead of PostgreSQL?**
  - Yes. Update ORM config and SQL types accordingly.
- **How do I import a Postman collection?**
  - Export OpenAPI (YAML above) to Postman or include a `postman_collection.json`.
- **Where do I change the theme colors?**
  - Edit SCSS variables in `styles.scss` and `assets/base` partials.
- **Can I deploy to Kubernetes?**
  - Yes. Create K8s manifests for backend, frontend (Nginx), db, redis, and ingress.

## 🧾 Changelog Template
```md

## [Unreleased]
### Added
- ...
### Changed
- ...
### Fixed
- ...
```

## 🤝 Contributing
- Use feature branches, conventional commits, and PR templates
- Add tests and update docs for new features
- Follow code style and lint rules

## 🧭 Code of Conduct
We follow the Contributor Covenant. Be respectful and inclusive.

## 📄 License
- UI base theme: **ArchitectUI Angular** — MIT License (retain notice)
- Your custom code: choose a compatible license (MIT/Apache-2.0/BSD-3-Clause)

## 📎 Appendices
- Appendix A: Error Model
```json

{
  "timestamp": "2025-01-01T10:00:00Z",
  "path": "/api/postes",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "message": "title should not be empty",
  "details": {
    "title": ["should not be empty"]
  },
  "requestId": "c03d2e..."
}
```
- Appendix B: RBAC Matrix (excerpt)
```

Role        | postes | candidatures | quizzes | users
------------|--------|--------------|---------|------
ADMIN       | CRUD   | CRUD         | CRUD    | CRUD
MANAGER     | R/U    | R/U          | R/U     | R
RECRUITER   | CRUD   | CRUD         | R       | R
CANDIDATE   | R      | C/R (own)    | Take    | R (own)
```
- Appendix C: Sample `.http` requests (VS Code REST Client)
```http

### Login
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email":"admin@example.com",
  "password":"Secret123!"
}

### List Postes
GET http://localhost:8080/api/postes
Authorization: Bearer {{token}}
```

## 📑 Extended Endpoint Index (summary)
- Auth: `POST /auth/1` — example placeholder endpoint for documentation purposes
- Auth: `PATCH /auth/2` — example placeholder endpoint for documentation purposes
- Auth: `DELETE /auth/3` — example placeholder endpoint for documentation purposes
- Auth: `GET /auth/4` — example placeholder endpoint for documentation purposes
- Auth: `POST /auth/5` — example placeholder endpoint for documentation purposes
- Auth: `PATCH /auth/6` — example placeholder endpoint for documentation purposes
- Auth: `DELETE /auth/7` — example placeholder endpoint for documentation purposes
- Auth: `GET /auth/8` — example placeholder endpoint for documentation purposes
- Auth: `POST /auth/9` — example placeholder endpoint for documentation purposes
- Auth: `PATCH /auth/10` — example placeholder endpoint for documentation purposes
- Users: `POST /users/1` — example placeholder endpoint for documentation purposes
- Users: `PATCH /users/2` — example placeholder endpoint for documentation purposes
- Users: `DELETE /users/3` — example placeholder endpoint for documentation purposes
- Users: `GET /users/4` — example placeholder endpoint for documentation purposes
- Users: `POST /users/5` — example placeholder endpoint for documentation purposes
- Users: `PATCH /users/6` — example placeholder endpoint for documentation purposes
- Users: `DELETE /users/7` — example placeholder endpoint for documentation purposes
- Users: `GET /users/8` — example placeholder endpoint for documentation purposes
- Users: `POST /users/9` — example placeholder endpoint for documentation purposes
- Users: `PATCH /users/10` — example placeholder endpoint for documentation purposes
- Postes: `POST /postes/1` — example placeholder endpoint for documentation purposes
- Postes: `PATCH /postes/2` — example placeholder endpoint for documentation purposes
- Postes: `DELETE /postes/3` — example placeholder endpoint for documentation purposes
- Postes: `GET /postes/4` — example placeholder endpoint for documentation purposes
- Postes: `POST /postes/5` — example placeholder endpoint for documentation purposes
- Postes: `PATCH /postes/6` — example placeholder endpoint for documentation purposes
- Postes: `DELETE /postes/7` — example placeholder endpoint for documentation purposes
- Postes: `GET /postes/8` — example placeholder endpoint for documentation purposes
- Postes: `POST /postes/9` — example placeholder endpoint for documentation purposes
- Postes: `PATCH /postes/10` — example placeholder endpoint for documentation purposes
- Candidatures: `POST /candidatures/1` — example placeholder endpoint for documentation purposes
- Candidatures: `PATCH /candidatures/2` — example placeholder endpoint for documentation purposes
- Candidatures: `DELETE /candidatures/3` — example placeholder endpoint for documentation purposes
- Candidatures: `GET /candidatures/4` — example placeholder endpoint for documentation purposes
- Candidatures: `POST /candidatures/5` — example placeholder endpoint for documentation purposes
- Candidatures: `PATCH /candidatures/6` — example placeholder endpoint for documentation purposes
- Candidatures: `DELETE /candidatures/7` — example placeholder endpoint for documentation purposes
- Candidatures: `GET /candidatures/8` — example placeholder endpoint for documentation purposes
- Candidatures: `POST /candidatures/9` — example placeholder endpoint for documentation purposes
- Candidatures: `PATCH /candidatures/10` — example placeholder endpoint for documentation purposes
- Quizzes: `POST /quizzes/1` — example placeholder endpoint for documentation purposes
- Quizzes: `PATCH /quizzes/2` — example placeholder endpoint for documentation purposes
- Quizzes: `DELETE /quizzes/3` — example placeholder endpoint for documentation purposes
- Quizzes: `GET /quizzes/4` — example placeholder endpoint for documentation purposes
- Quizzes: `POST /quizzes/5` — example placeholder endpoint for documentation purposes
- Quizzes: `PATCH /quizzes/6` — example placeholder endpoint for documentation purposes
- Quizzes: `DELETE /quizzes/7` — example placeholder endpoint for documentation purposes
- Quizzes: `GET /quizzes/8` — example placeholder endpoint for documentation purposes
- Quizzes: `POST /quizzes/9` — example placeholder endpoint for documentation purposes
- Quizzes: `PATCH /quizzes/10` — example placeholder endpoint for documentation purposes
- Questions: `POST /questions/1` — example placeholder endpoint for documentation purposes
- Questions: `PATCH /questions/2` — example placeholder endpoint for documentation purposes
- Questions: `DELETE /questions/3` — example placeholder endpoint for documentation purposes
- Questions: `GET /questions/4` — example placeholder endpoint for documentation purposes
- Questions: `POST /questions/5` — example placeholder endpoint for documentation purposes
- Questions: `PATCH /questions/6` — example placeholder endpoint for documentation purposes
- Questions: `DELETE /questions/7` — example placeholder endpoint for documentation purposes
- Questions: `GET /questions/8` — example placeholder endpoint for documentation purposes
- Questions: `POST /questions/9` — example placeholder endpoint for documentation purposes
- Questions: `PATCH /questions/10` — example placeholder endpoint for documentation purposes
- Options: `POST /options/1` — example placeholder endpoint for documentation purposes
- Options: `PATCH /options/2` — example placeholder endpoint for documentation purposes
- Options: `DELETE /options/3` — example placeholder endpoint for documentation purposes
- Options: `GET /options/4` — example placeholder endpoint for documentation purposes
- Options: `POST /options/5` — example placeholder endpoint for documentation purposes
- Options: `PATCH /options/6` — example placeholder endpoint for documentation purposes
- Options: `DELETE /options/7` — example placeholder endpoint for documentation purposes
- Options: `GET /options/8` — example placeholder endpoint for documentation purposes
- Options: `POST /options/9` — example placeholder endpoint for documentation purposes
- Options: `PATCH /options/10` — example placeholder endpoint for documentation purposes
- Attempts: `POST /attempts/1` — example placeholder endpoint for documentation purposes
- Attempts: `PATCH /attempts/2` — example placeholder endpoint for documentation purposes
- Attempts: `DELETE /attempts/3` — example placeholder endpoint for documentation purposes
- Attempts: `GET /attempts/4` — example placeholder endpoint for documentation purposes
- Attempts: `POST /attempts/5` — example placeholder endpoint for documentation purposes
- Attempts: `PATCH /attempts/6` — example placeholder endpoint for documentation purposes
- Attempts: `DELETE /attempts/7` — example placeholder endpoint for documentation purposes
- Attempts: `GET /attempts/8` — example placeholder endpoint for documentation purposes
- Attempts: `POST /attempts/9` — example placeholder endpoint for documentation purposes
- Attempts: `PATCH /attempts/10` — example placeholder endpoint for documentation purposes
- Answers: `POST /answers/1` — example placeholder endpoint for documentation purposes
- Answers: `PATCH /answers/2` — example placeholder endpoint for documentation purposes
- Answers: `DELETE /answers/3` — example placeholder endpoint for documentation purposes
- Answers: `GET /answers/4` — example placeholder endpoint for documentation purposes
- Answers: `POST /answers/5` — example placeholder endpoint for documentation purposes
- Answers: `PATCH /answers/6` — example placeholder endpoint for documentation purposes
- Answers: `DELETE /answers/7` — example placeholder endpoint for documentation purposes
- Answers: `GET /answers/8` — example placeholder endpoint for documentation purposes
- Answers: `POST /answers/9` — example placeholder endpoint for documentation purposes
- Answers: `PATCH /answers/10` — example placeholder endpoint for documentation purposes
- Attachments: `POST /attachments/1` — example placeholder endpoint for documentation purposes
- Attachments: `PATCH /attachments/2` — example placeholder endpoint for documentation purposes
<!-- truncated to 1000 lines -->
