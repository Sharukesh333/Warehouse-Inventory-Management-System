# Warehouse Management System

Full-stack warehouse management application built with Spring Boot, PostgreSQL, React, and Vite.

## Features

- JWT-based authentication
- Product, category, supplier, warehouse, inventory, order, and user management
- Stock in/out and low-stock tracking
- Responsive React operations dashboard
- Docker Compose setup for frontend, backend, and PostgreSQL

## Tech Stack

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL
- Frontend: React, Vite, Axios, Lucide icons
- Deployment: Docker, Docker Compose, Nginx

## Quick Start With Docker

1. Copy the environment example:

```powershell
Copy-Item .env.example .env
```

2. Edit `.env` and set secure values, especially:

```env
POSTGRES_PASSWORD=your-secure-password
JWT_SECRET=your-long-random-secret-at-least-32-characters
```

3. Start the full stack:

```powershell
docker compose up --build
```

4. Open the app:

```text
http://localhost:5173
```

The frontend container proxies `/api` requests to the backend container.

## Local Development

Backend:

```powershell
cd warehouse-management-system-backend
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd warehouse-management-system-frontent
Copy-Item .env.example .env
npm install
npm run dev
```

## Production Configuration

Use environment variables instead of editing `application.yaml`.

Required backend variables:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`

Recommended production values:

```env
SPRING_PROFILES_ACTIVE=prod
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRINGDOC_ENABLED=false
```

For the first deployment, `update` can create tables automatically. For serious production use, switch to migrations such as Flyway or Liquibase and use `validate`.

## Build Checks

Frontend:

```powershell
cd warehouse-management-system-frontent
npm run lint
npm run build
```

Backend:

```powershell
cd warehouse-management-system-backend
.\mvnw.cmd test
.\mvnw.cmd package
```

## Deployment Notes

- Do not commit `.env` files.
- Do not commit `node_modules`, `dist`, or `target`.
- Use a strong `JWT_SECRET`.
- Configure CORS/proxy according to your hosting platform if frontend and backend are hosted on different domains.
- Keep PostgreSQL data in a persistent volume or managed database.
