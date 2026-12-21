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

## Phase 2 authentication and security

Flyway migration `V3__security_accounts_and_sessions.sql` adds user accounts, hashed refresh sessions, and password reset challenges. It leaves V1 and V2 unchanged. The application now requires HTTPS in production and uses short-lived signed bearer tokens, rotating HttpOnly refresh cookies, BCrypt password hashes, role checks, and authenticated history actors.

Set these additional Render environment variables:

| Variable | Value |
| --- | --- |
| `JWT_SECRET` | Base64 encoded random secret containing at least 32 bytes; keep stable across instances |
| `PASSWORD_RESET_HASH_SECRET` | Separate random secret of at least 32 characters |
| `SECURITY_BOOTSTRAP_ADMIN_EMAIL` | Initial HR administrator email, only used if the account table is empty |
| `SECURITY_BOOTSTRAP_ADMIN_PASSWORD` | Strong initial password; remove from environment after first successful bootstrap |
| `AUTH_COOKIE_SECURE` | `true` in production; `false` for local HTTP development |
| `MAIL_HOST` | SMTP server host for password reset messages |
| `MAIL_PORT` | SMTP server port, commonly 587 with STARTTLS |
| `MAIL_USERNAME` | SMTP account |
| `MAIL_PASSWORD` | SMTP credential or app password |
| `MAIL_FROM` | Verified sender address |

Generate secrets with a cryptographically secure random generator. Do not use the example strings from test configuration. Keep JWT and OTP hash secrets identical across backend instances, and rotate them only with a planned session invalidation. Configure `CORS_ALLOWED_ORIGINS` with exact frontend origins, comma-separated if needed. The browser refresh cookie uses `SameSite=None; Secure` in production. Vercel and Render default domains are cross-site, and browser third-party-cookie policies may block that cookie; use same-site custom domains or a same-site reverse proxy for reliable session restoration.

On first deployment, confirm the Railway database backup, deploy the backend, and inspect Flyway's V3 result before creating accounts. If the account table is empty, startup requires bootstrap email and password. Sign in once as that administrator, then remove the bootstrap password from the environment. HR administrators provision linked employee and manager accounts in **User accounts**; employee and manager account email must match the linked employee record.

### Role access

| Role | Main access |
| --- | --- |
| `HR_ADMIN` | Employee and department administration, user accounts, all employee records and filters |
| `MANAGER` | Dashboard and direct reports in the manager's department; limited employee fields |
| `EMPLOYEE` | Own profile, permitted contact updates, own department and history, password change |

Key endpoints include `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`, `/api/auth/me`, `/api/auth/change-password`, `/api/auth/forgot-password`, `/api/auth/verify-otp`, `/api/auth/reset-password`, `/api/admin/users`, `/api/managers/department/{departmentId}`, `/api/manager/dashboard`, `/api/manager/team`, and `/api/me/profile`. Employee and department administration endpoints require `HR_ADMIN`; manager and self-service endpoints apply server-side ownership and department checks.

Password reset uses a six-digit, five-minute OTP, limits attempts and request frequency, and returns an enumeration-safe response. SMTP must be configured for delivery. A database record or a generic successful response does not prove email delivery.

### Verification status

The automated backend and frontend checks are the local verification for this implementation. The MySQL V3 migration and SMTP delivery must still be confirmed in the target Railway/Render environment, and browser cookie behavior must be checked on the deployed frontend/backend domains. No production deployment has been performed.
