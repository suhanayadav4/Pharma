# PharmaGuard 360 — Deployment Guide

PharmaGuard 360 includes ready-to-use configurations for **Render (1-Click Blueprint)**, **Railway**, and **Docker Compose** (PostgreSQL + Spring Boot 3.5.16 + React/Nginx).

---

## Option 1: 1-Click Cloud Deploy on Render (Free Tier Supported)

1. Push this repository to GitHub (already synced to `https://github.com/suhanayadav4/Pharma.git`).
2. Sign in to [Render](https://dashboard.render.com) -> **New +** -> **Blueprint**.
3. Connect your `suhanayadav4/Pharma` repository; Render automatically detects [render.yaml](./render.yaml).
4. Review and click **Apply**. Render provisions:
   - `pharmaguard-db` (managed PostgreSQL, migrations `V1`–`V14` run automatically on boot)
   - `pharmaguard-backend` (Docker Java 25 Spring Boot API on `/api/v1/health`)
   - `pharmaguard-frontend` (React + Vite static site wired to `pharmaguard-backend` via `VITE_API_BASE_URL`)
5. *(Optional)* In `pharmaguard-backend` -> **Environment**, add `GEMINI_API_KEY` for live Gemini AI Copilot responses (without it, the Copilot runs in deterministic rule-based mode), and restrict `CORS_ALLOWED_ORIGINS` to your frontend `.onrender.com` URL.

---

## Option 2: Cloud Deploy on Railway

1. Sign in to [Railway](https://railway.app) -> **New Project** -> **Deploy from GitHub repo** (`suhanayadav4/Pharma`).
2. Add a **PostgreSQL** database service in the Railway project.
3. Add the **Backend** service with **Root Directory** = `backend` (Railway automatically builds [backend/Dockerfile](./backend/Dockerfile)) and set environment variables:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DB_HOST=${{Postgres.PGHOST}}`
   - `DB_PORT=${{Postgres.PGPORT}}`
   - `DB_NAME=${{Postgres.PGDATABASE}}`
   - `DB_USER=${{Postgres.PGUSER}}`
   - `DB_PASSWORD=${{Postgres.PGPASSWORD}}`
   - `JWT_SECRET=<32+ character random secret>`
   - `CORS_ALLOWED_ORIGINS=*` (or your Railway frontend URL)
4. Add the **Frontend** service with **Root Directory** = `frontend` (uses [frontend/Dockerfile](./frontend/Dockerfile)), generate a public domain, and set `BACKEND_URL=http://<backend-private-domain>:8082` (or `VITE_API_BASE_URL=https://<backend-public-domain>`).

---

## Option 3: Local / VPS Production Stack with Docker Compose

From the repository root (`d:\PharmaGuard`):

```bash
docker compose up --build -d
```

- **Frontend:** `http://localhost:3000/`
- **Backend API:** `http://localhost:8082/api/v1/health`
- **PostgreSQL:** `localhost:5432` (`pharmaguard_db`)
