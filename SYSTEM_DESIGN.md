# Yidong Manager System Design

## 1. Overview
A two-sided productivity system built with Spring Boot 3 (Java 17) and Vue 3 (Vite) to manage daily work logs. Employees submit geo-tagged work entries, managers review logs, assign tasks, and send notifications. Role-based access control (employee vs. admin) enforces scoped features.

## 2. High-Level Architecture
```
┌────────────┐       HTTPS/REST       ┌──────────────────────┐
│ Vue 3 App  │ ◀────────────────────▶ │ Spring Boot Backend  │
│ (Vite)     │                        │ (JWT Auth, Services) │
└────────────┘                        └─────────┬────────────┘
                                               │
                                         PostgreSQL DB
```
- **Frontend**: Single Vue 3 codebase with role-gated routes. Two UI shells: employee log workspace and admin dashboard. Consumes REST APIs, stores JWT in memory (Pinia).
- **Backend**: Spring Boot with Spring Security (JWT), JPA/Hibernate, MapStruct for DTOs. Exposes REST APIs for auth, logs, tasks, notifications, search.
- **Database**: PostgreSQL (can swap for MySQL). Tables: `users`, `work_logs`, `work_entries`, `tasks`, `notifications`.

## 3. Domain Model
- `User`: `id`, `username`, `password`, `full_name`, `phone`, `role`, `status`.
- `WorkLog`: `id`, `user_id`, `date`, `summary_status`.
- `WorkEntry`: `id`, `work_log_id`, `location_label`, `latitude`, `longitude`, `project`, `content`, `start_time`, `end_time`, `progress_note`, `editable_until`.
- `Task`: `id`, `assignee_id`, `title`, `description`, `due_date`, `priority`, `status`, `created_by`, `created_at`.
- `Notification`: `id`, `recipient_id`, `type (TASK_ASSIGN | REMIND_REPORT)`, `payload_json`, `read_flag`, `created_at`.

## 4. Key Backend Modules
1. **Auth Module**
   - Endpoints: `/api/auth/login`, `/api/auth/register-admin` (protected), `/api/auth/profile`.
   - Uses Spring Security + JWT; password hashed via BCrypt; only admins can register new admins/employees.
2. **Employee Log Module**
   - `/api/logs` CRUD for daily logs; auto-create `WorkLog` per day per employee.
   - `/api/logs/{date}/entries` to add/update entries. Validate editing window (same day).
3. **Search & Export Module**
   - `/api/logs/search?userId&dateFrom&dateTo&location&page` returns paged logs with entries.
   - `/api/logs/export?format=csv` streams CSV for filtered results.
4. **Task Module**
   - `/api/tasks` for managers to assign/list tasks; employees can update status/progress.
5. **Notification Module**
   - Persist notifications; placeholder `NotificationDispatcher` for future SMS integration (interface ready, default logs). Trigger on task assignment or reminder.
6. **Geo Module**
   - Accepts raw `latitude/longitude` from frontend plus optional resolved address. Provide service interface for free geocoding APIs (e.g., OpenStreetMap Nominatim) to be wired later.

## 5. Frontend Pages & Flows
- **Auth Layout**: Login form (username/password). Registration hidden unless admin session creates user.
- **Employee Workspace**
  - Daily timeline showing entries; form to add entry fields (location text, map pin optional, project, content, time range, progress).
  - GPS helper button: use browser Geolocation API; fallback manual entry. Provide hook to call backend geocode endpoint once API key available.
  - Progress report toast + notification history.
- **Admin Dashboard**
  - Default view shows last 7 days aggregated cards, searchable table filtered by employee, phone, date range, location.
  - Task assignment drawer to pick employee, title, due date, priority.
  - Notification center listing reminders sent.
- **Theme**: Tailwind CSS with green primary palette (#2e7d32). Provide dark-on-light with accent buttons.

## 6. Technology Stack
- Backend: Spring Boot 3.3, Maven, Java 17, Spring Security, Spring Data JPA, MapStruct, Lombok, PostgreSQL driver, Flyway.
- Frontend: Vue 3 + TypeScript, Vite, Pinia, Vue Router, Axios, Tailwind CSS, Component library (Element Plus green theme) or custom.

## 7. API Contracts (sample)
- `POST /api/logs` Body: `{date, entries:[...]}` Response: created log with entry IDs.
- `GET /api/logs/search` Query: `employeeId?, phone?, dateFrom?, dateTo?, locationKeyword?, page?, size?` Response: paged list + summary stats.
- `POST /api/tasks` Body: `{assigneeId, title, description, dueDate, priority}` -> triggers notification placeholder.
- `POST /api/notifications/remind` Body: `{employeeIds[], message}` -> create reminder notifications.

## 8. Security & Permissions
- JWT stored in HttpOnly cookie (or Authorization header). Role-based method security via `@PreAuthorize`.
- Employees limited to self resources (`@PostAuthorize("returnObject.userId == principal.id")`). Admin role can access all endpoints.

## 9. Deployment Considerations
- Dockerfile for backend (JDK 17) and frontend (nginx). docker-compose with PostgreSQL.
- Env vars for DB credentials, JWT secret, SMS API key placeholder.

## 10. Next Steps
1. Scaffold Spring Boot project with modules and sample endpoints.
2. Scaffold Vue 3 project with auth + dashboards.
3. Implement GPS capture using browser Geolocation, store lat/long.
4. Integrate export (CSV) endpoint.
5. Plug SMS provider when API available.
