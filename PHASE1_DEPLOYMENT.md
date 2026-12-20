# Orgnexa Phase 1 deployment

## Database migration

Back up the Railway MySQL database before deploying. Flyway applies `V1__initial_employee_schema.sql` on a new database. For an existing database without a Flyway history table, Flyway baselines it at version 1 and applies `V2__employee_phase_one.sql`, which adds/backfills Phase 1 fields and creates the sequence and history tables. Existing employee rows are retained; legacy IDs are used to create stable `EMP-####` codes. Hibernate runs with `ddl-auto=validate` after migration.

Confirm the schema matches the deployed application's current employee and department table names before applying V2 to a customized schema. The migration uses MySQL syntax.

## Render backend environment

Set these values in the Render service environment (never commit secrets):

| Variable | Value |
| --- | --- |
| `DB_HOST` | Railway MySQL host |
| `DB_PORT` | Railway MySQL port |
| `DB_NAME` | Railway database/schema name |
| `DB_USERNAME` | Railway database user |
| `DB_PASSWORD` | Railway database password |
| `CORS_ALLOWED_ORIGINS` | Exact Vercel origin, for example `https://orgnexa.vercel.app` |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary cloud name |
| `CLOUDINARY_API_KEY` | Cloudinary API key |
| `CLOUDINARY_API_SECRET` | Cloudinary API secret |

The service listens on Render's `PORT` value and defaults locally to 10000. Cloudinary values may remain empty if photo support is not yet configured; uploads then return a clear server configuration error.

## Vercel frontend

Set `VITE_API_BASE_URL` to the public Render origin, without an `/api` suffix (for example `https://your-service.onrender.com`). Deploy the `frontend` directory as the Vercel project root. `frontend/vercel.json` rewrites direct route requests to the SPA entry point. Rebuild after changing environment variables.

For local development, Vite proxies `/api` to `http://localhost:8989`; set `VITE_API_BASE_URL` when using another local backend port.

## Verification commands

From the repository root:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

From `frontend`:

```powershell
npm test
npm run build
```

The current application has no authentication or authorization. Do not expose employee records to the public internet or use it with real HR data until access control, audit identity, and privacy controls have been implemented and reviewed. The history actor currently identifies itself as `system (authentication not configured)`.
