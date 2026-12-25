# Job Tracker

A full-stack web app for tracking job applications. Create an account, log each application, and upload supporting files such as your CV or cover letter.

## Features

- Register and log in with JWT authentication
- Create, update, and delete job applications
- Upload files to an application (stored in S3, emulated with LocalStack during development)
- Spring Security filter chain that protects the API
- React frontend with login, registration, and dashboard pages

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot, Spring Data JPA, Spring Security, Spring Validation, jjwt |
| Database | PostgreSQL 15 |
| File storage | AWS S3 SDK (LocalStack locally) |
| Frontend | React 19, Vite |
| Infrastructure | Docker Compose |

## Project structure

```
backend/    Spring Boot API (application, auth, file, security, user packages)
frontend/   React app (pages, context, api client)
infra/      docker-compose.yml for PostgreSQL and LocalStack (S3)
```

## Getting started

**Prerequisites:** Java 17, Node.js 20+, Docker

1. Start PostgreSQL and LocalStack:
   ```bash
   cd infra
   docker compose up -d
   ```
2. Check `backend/src/main/resources/application.properties`. Make sure the database URL, S3 endpoint, and bucket match the Docker setup. Do not commit real credentials.
3. Run the API:
   ```bash
   cd backend
   ./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
   ```
4. Run the frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Log in and receive a JWT |
| GET | `/api/user/profile` | Get the logged-in user's profile |
| PUT | `/api/applications/{id}` | Update an application |
| DELETE | `/api/applications/{id}` | Delete an application |
| POST | `/api/applications/{id}/upload` | Upload a file to an application |

## Before deploying

- Change the PostgreSQL password. `backend/compose.yaml` uses a simple placeholder password, and `infra/docker-compose.yml` sets its own.
- Move secrets out of `application.properties` and into environment variables.

## Author

Arnt Htoo Ko: Bachelor of Information Science (CS and IT double major), Massey University
