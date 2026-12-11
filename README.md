# Event Management & Registration Platform

A straightforward multi-tenant event platform. Organizations create and publish events, define ticket inventory, collect registrations, and export participants. Public event pages require no login.

## Stack

- Spring Boot 3, Spring Security/JWT, Spring Data JPA, Flyway, and Java 21
- PostgreSQL for relational integrity, transactions, JSONB page/form configuration, and concurrent ticket inventory
- React, Vite, TypeScript, Tailwind CSS, and reusable UI primitives

## Local setup

1. Create a PostgreSQL database named `event_platform`.
2. Copy `backend/.env.example` values into your environment, or use the defaults in `application.yml`.
3. Start the backend with `cd backend` then `./mvnw spring-boot:run` (`mvnw.cmd` on Windows).
4. Start the frontend with `cd frontend`, `npm install`, then `npm run dev`.
5. Open `http://localhost:5173`.

Flyway creates the schema on first backend start. Uploaded images are stored in `backend/uploads` and served at `/uploads/...`.

## Test accounts

Created automatically when absent:

- Organization: `organizer@eventcraft.local` / `Organizer@123`
- Admin: `admin@eventcraft.local` / `Admin@123`

## API areas

- `/api/auth/*`: organization registration, JWT login, and current user
- `/api/org/*`: authenticated dashboard, event CRUD, lifecycle, registrations, CSV export, and uploads
- `/api/public/*`: published/closed event pages and transactional registration
- `/api/admin/*`: admin overview, organization activation, and event takedown

## Schema summary

`organizations` own `events`; each event owns `ticket_categories`; each registration references its event and ticket category. `page_config`, `form_schema`, and `form_responses` use PostgreSQL JSONB so custom fields can evolve without a migration for every field.

## Assumptions

- Dates and registration windows are stored as ISO dates/timestamps and evaluated in UTC.
- The first version uses local image storage; Cloudinary can be added later because only returned URLs are persisted.
- The frontend keeps the builder compact while preserving the end-to-end event, ticket, public registration, and management workflows.
