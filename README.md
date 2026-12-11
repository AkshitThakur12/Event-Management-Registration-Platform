# EventCraft — Event Management & Registration Platform

**Built by Akshit Thakur**

> Demo walkthrough video:https://drive.google.com/file/d/1tixn5fmI32MEd4EB4RRNVlcZqlzvWSS5/view?usp=drive_link

EventCraft is a full-stack event publishing and registration platform. Organizers create branded events, configure ticket categories and prices, publish event pages, and manage attendees. Visitors browse published events, book without an account, complete a demo checkout, and receive a printable QR-code ticket.

## Features

### Organizer

- Organization sign-up and JWT login/logout
- Dashboard with event and registration statistics
- Event creation, editing, publishing, closing, and cancellation
- Ticket categories with quantities and prices
- Event logo and banner support
- Landing-page theme color and font configuration
- Custom registration fields stored as JSONB
- Participant management and CSV export
- Local image upload endpoint

### Visitor

- Public event discovery at `/visitor`
- Published event cards with branding, date, capacity, and ticket prices
- Booking without visitor login or registration
- Demo payment gateway with no real charges
- Confirmation code and printable digital ticket
- Free client-side QR-code generation

### Admin

- Platform overview endpoint
- Activate or deactivate organizations
- Take down events
- Automatically seeded admin account

## Technology stack

- Java 21 and Spring Boot 3.3
- Spring Web, Spring Data JPA, Hibernate, Spring Security, and JWT
- PostgreSQL and Flyway
- React, TypeScript, Vite, Tailwind CSS, and React Router
- Axios, Lucide icons, and `qrcode.react`
- Springdoc OpenAPI for Swagger UI

PostgreSQL provides relational integrity for organizations, events, tickets, and registrations. JSONB is used for flexible landing-page settings and custom form responses. Spring Boot and React keep the application easy to explain and extend.

## Project structure

```text
backend/
  src/main/java/com/eventplatform/
  src/main/resources/db/migration/
frontend/
  src/components/
  src/context/
  src/pages/
  src/lib/
```

## Prerequisites

- Java 21+
- Node.js 18+
- PostgreSQL 14+

## Local setup

### 1. Create the database

```sql
CREATE DATABASE event_platform;
```

The default database configuration is:

```text
URL:      jdbc:postgresql://localhost:5432/event_platform
Username: postgres
Password: postgres
```

Copy the example environment files if you need custom values:

```powershell
Copy-Item backend/.env.example backend/.env
Copy-Item frontend/.env.example frontend/.env
```

### 2. Start the backend

Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
cd backend
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. Flyway creates or updates the schema during startup.

### 3. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Demo accounts

These accounts are seeded automatically when absent:

| Persona | Email | Password |
|---|---|---|
| Organizer | `organizer@eventcraft.local` | `Organizer@123` |
| Admin | `admin@eventcraft.local` | `Admin@123` |

Visitors do not need accounts. They provide attendee details during booking.

## Demo walkthrough

### Organizer

1. Open `/register` or sign in with the organizer account.
2. Click **Create event**.
3. Enter event details, date, venue, logo, and banner.
4. Add ticket categories, quantities, and prices.
5. Choose the landing-page color and font.
6. Save and publish the event.

### Visitor

1. Open `/visitor`.
2. Browse published event cards.
3. Select an event and ticket category.
4. Enter name, email, phone, and any custom fields.
5. Continue to the demo payment screen.
6. Complete checkout.
7. View, scan, or print the generated QR ticket.

### Organizer management

1. Return to the dashboard.
2. Open **Manage** for the event.
3. View registrations and capacity statistics.
4. Export attendees as CSV.

## Swagger UI

With the backend running:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

For protected endpoints, obtain a JWT from `/api/auth/login`, click **Authorize**, and enter:

```text
Bearer YOUR_JWT_TOKEN
```

## API overview

### Authentication

```text
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me
```

### Organizer

```text
GET    /api/org/dashboard
GET    /api/org/events
POST   /api/org/events
GET    /api/org/events/{id}
PUT    /api/org/events/{id}
PATCH  /api/org/events/{id}/status
DELETE /api/org/events/{id}
GET    /api/org/events/{id}/registrations
GET    /api/org/events/{id}/registrations/export
POST   /api/org/upload
```

### Public visitor

```text
GET  /api/public/events
GET  /api/public/events/{slug}
POST /api/public/events/{slug}/register
```

### Admin

```text
GET   /api/admin/overview
PATCH /api/admin/orgs/{id}/toggle-active
PATCH /api/admin/events/{id}/takedown
```

## Database schema

```text
organizations
  └── events
        ├── ticket_categories
        └── registrations
```

- `organizations`: identity, credentials, role, active status, and branding.
- `events`: title, slug, schedule, venue, branding, status, capacity, registration window, page configuration, and form schema.
- `ticket_categories`: name, description, price, total quantity, and booked quantity.
- `registrations`: unique code, attendee details, ticket category, dynamic responses, and timestamp.

Ticket inventory is locked during booking to prevent overselling.

## Configuration

See `backend/.env.example` and `frontend/.env.example`.

Important backend variables:

```text
DB_URL
DB_USER
DB_PASS
JWT_SECRET
JWT_EXPIRATION_MS
MAIL_HOST
MAIL_PORT
MAIL_USERNAME
MAIL_PASSWORD
CORS_ALLOWED_ORIGINS
UPLOAD_DIR
```

Frontend configuration:

```text
VITE_API_BASE_URL=http://localhost:8080
```

Email failures do not roll back successful bookings. Uploaded files are stored locally and served from `/uploads/...` by default.

## Testing and builds

```bash
cd backend
./mvnw test
./mvnw -DskipTests package
```

```bash
cd frontend
npm run build
```

## Assumptions

- Checkout is a demo payment flow; no real payment provider is connected.
- Visitor accounts are intentionally not required.
- QR codes are generated in the browser and use no paid external service.
- Registration windows and timestamps are evaluated in UTC.
- The public visitor page lists only events with `PUBLISHED` status.
- JSONB stores flexible custom fields without requiring a migration for each new field.

## License

This project is intended for demonstration and educational use.
