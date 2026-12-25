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

1. Create the environment file for Docker Compose and set a database password:
   ```bash
   cd infra
   cp .env.example .env        # Windows: copy .env.example .env
   ```
   Edit `infra/.env` and replace `DB_PASSWORD=change-me` with your own password.
2. Start PostgreSQL and LocalStack:
   ```bash
   docker compose up -d
   ```
3. Set the backend environment variables. The API reads its secrets from the environment, so nothing sensitive is stored in the repo:
   - `DB_PASSWORD`: the same password as in `infra/.env`
   - `JWT_SECRET`: a Base64-encoded key of at least 32 bytes. Generate one with `openssl rand -base64 48`
   - `DB_URL`, `DB_USERNAME`, `S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY` are optional. Defaults point to the local Docker services. `backend/.env.example` lists them all.

   Windows PowerShell:
   ```powershell
   $env:DB_PASSWORD = "your-password"
   $b = New-Object byte[] 48
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
   $env:JWT_SECRET = [Convert]::ToBase64String($b)
   ```
   macOS or Linux:
   ```bash
   export DB_PASSWORD="your-password"
   export JWT_SECRET="$(openssl rand -base64 48)"
   ```
4. Run the API in the same terminal:
   ```bash
   cd backend
   ./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
   ```
5. Run the frontend:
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

- Use a strong, unique `DB_PASSWORD` and `JWT_SECRET`. Store them in your hosting platform's secret manager, not in the repo.
- Never commit `.env` files. The `.gitignore` already excludes `.env`.

## Author

Arnt Htoo Ko: Bachelor of Information Science (CS and IT double major), Massey University
