# Power of Sight · 用眼睛發力

English | [繁體中文](README.zh-TW.md)

[![CI](https://github.com/libbyhu/power-of-sight/actions/workflows/ci.yml/badge.svg)](https://github.com/libbyhu/power-of-sight/actions/workflows/ci.yml)

> A personal room for everything you've read and watched — no sorting required.

**Live:** https://power-of-sight.vercel.app

![Home page: a pixel-art castle library lounge](docs/images/castle-lounge.png)

Every member gets a private room to name, describe, and fill with the books, films, series and anime they have read, watched, or want to.
Nothing has to be sorted first: type, status and keywords are only filters, and with no filter everything sits together.
Preference (♥), notes, status and finish date are all optional.

On the first visit, the home page plays a 12-second intro: a small traveller carries a candle up a red-brick staircase, opens a wooden door, and the camera pulls back to reveal a castle library lounge at night. The scene is drawn in code on a 480 × 270 pixel canvas, with no image files.

The interface is bilingual (Traditional Chinese and English).

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | Next.js 16 (App Router), React 19, TypeScript, Tailwind CSS, next-intl (zh-TW / en) |
| Backend | Spring Boot 3.5, Java 21, Spring Security, Spring Data JPA, Flyway |
| Auth | Email and password (BCrypt); the backend issues a JWT stored in an httpOnly cookie |
| Database | H2 for local development (no install); PostgreSQL 18 on Neon in production; `docker-compose.yml` for a local PostgreSQL |
| Deployment | Vercel (frontend), Railway (backend, Docker), Neon (PostgreSQL), all in Singapore |
| Tests | JUnit 5 + MockMvc integration tests (18) |

```
Browser ──► Next.js (Vercel) ──/api/*──► Spring Boot (Railway, Docker) ──► PostgreSQL (Neon)
            UI, i18n            proxy     auth, authorization, business logic
```

The browser talks only to Next.js, which forwards `/api/*` to Spring Boot. Because the frontend and API share one origin, the session cookie needs no cross-origin setup. Local development uses the same layout: Next.js on `:3000`, Spring Boot on `:8080`, and H2 by default.

## Running locally

Requirements: **JDK 21** and **Node.js 24 or later**. The Maven Wrapper picks the JDK from `JAVA_HOME`, so make sure it points to JDK 21.

**1. Start the backend** (first terminal)

```bash
cd backend
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
```

Wait for `Started PowerOfSightApplication`. Data is stored in `backend/.local-data/`.

**2. Start the frontend** (second terminal)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:3000, create a room, and start adding entries.

**Using PostgreSQL** (optional, requires Docker): see [Switching to PostgreSQL](docs/02-資料庫設計.md#切換到-postgresql) (in Traditional Chinese).

**Backend tests**

```bash
cd backend
./mvnw test
```

**Formatting before a commit**

```bash
cd frontend && npm run format && npm run lint
cd ../backend && ./mvnw spotless:apply
```

GitHub Actions checks formatting, runs the tests and builds the frontend and the Docker image on every pull request.

## Project structure

```
backend/                 Spring Boot
  Dockerfile             Production image (build on JDK, run on JRE)
  src/main/java/com/powerofsight/
    controller/          HTTP endpoints and request validation
    service/             Business logic: ownership, transactions, version checks
    repository/          Data access (JPA) and filter specifications
    entity/              JPA entities
    dto/                 API request and response types
    security/ config/    JWT, cookie and Spring Security configuration
    exception/           Unified error format
  src/main/resources/db/migration/   Flyway migrations
  src/test/              Integration tests
frontend/                Next.js
  vercel.json            Vercel settings (function region)
  app/[locale]/          Pages: home, sign in, register, room, add, entry, room settings, settings
  components/            Shared components
  lib/api/               API client and types
  messages/              Traditional Chinese and English strings
docs/                    Design documents (in Traditional Chinese)
```

## Design notes

- **Members can only reach their own data.** The member id comes only from the verified JWT; a request carrying `ownerId` is rejected, and another member's entry always returns 404, so the API never reveals whether it exists.
- **Stale screens cannot overwrite newer data.** Every entry has a `version`. When two windows edit the same entry, the later save gets a 409 and the user is asked to reload.
- **Sign-in security.** Passwords are hashed with BCrypt. The JWT lives in an httpOnly, `SameSite=Lax` cookie that frontend JavaScript cannot read. Unknown emails still run a password comparison, so response times do not reveal which emails are registered.
- **No forced categories.** A single `type` column decides labels such as "author" or "director"; there are no separate sections per media type.
- **A pixel scene drawn in code.** The intro animation and the home hero share one drawing module (`frontend/lib/castle`). The intro plays on the first visit, can be skipped or replayed, and respects the system's reduced-motion setting.
- **Deployment and cost.** All three services run in Singapore, close to users and to each other. The backend connection pool closes every connection after one minute idle, so the Neon database can suspend itself. The Docker image caps the JVM heap to keep memory use and cost predictable. Deployments run only after CI passes.
- **Mobile-first forms.** Inputs use 16px text on small screens (iOS Safari otherwise zooms in), touch targets are at least 44px, and the save button stays pinned to the bottom of the screen, so an entry can be saved with just a title.

Design documents (in Traditional Chinese): [Development guide](docs/00-開發規範.md) · [Architecture](docs/01-架構與技術選型.md) · [Database](docs/02-資料庫設計.md) · [API](docs/03-API規格.md) · [Progress](docs/04-進度與規劃.md) · [Roadmap](docs/05-上線路線圖.md) · [Deployment](docs/06-部署.md)

## History

Versions 1–7 used Next.js with Supabase. Version 8 rewrote the backend in Spring Boot, merged the four sections (books, films, series, anime) into a single room, moved to a dark castle-lounge theme, and added the intro animation.

[v0.9.0](https://github.com/libbyhu/power-of-sight/releases/tag/v0.9.0) (December 2026): first production release on Vercel, Railway and Neon, with a reworked mobile layout.
