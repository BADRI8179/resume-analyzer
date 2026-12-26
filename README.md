# AI Resume Analyzer

A full-stack web app where users submit resume text and get instant AI-generated
feedback (score, strengths, weaknesses, suggestions) plus a deterministic
keyword-match percentage for a target role.

**Stack:** Java 21 + Spring Boot 3.3.4 (backend) · React 18 + Tailwind CSS 3 (frontend) ·
MySQL · Google Gemini API (free tier) · Docker

> Dependency versions are pinned to match **Smart IT Service Desk** (Spring Boot 3.3.4,
> jjwt 0.12.6, Java 21, React 18.3.1, Vite 5.4.6, Tailwind 3.4.10, Recharts 2.12.7) so both
> projects share one consistent, real-world stack rather than drifting apart over time.

## Standout features

- **ATS health check** - a rule-based, no-AI checklist (contact details, standard sections, action verbs, quantified results, cliche phrases, length) with a 0-100 score. Same resume in, same score out. Logic: `backend/.../analysis/AtsChecker.java`.
- **Job description match** - paste a job posting (optional) and see which required skills your resume covers and which are gaps. Logic: `JobDescriptionMatcher.java`.
- **AI interview prep** - one click generates 8 questions (technical, behavioral, resume-gap) tailored to a saved scan, each with an answering tip. `POST /api/analyses/{id}/interview-prep`.
- **Resume X-ray** - your resume text with matched keywords, action verbs and weak phrases highlighted in place (deterministic).
- **Skill-gap roadmap** - missing skills from the keyword bank and job description, prioritised, with learning links.
- **AI cover letter** - `POST /api/analyses/{id}/cover-letter`, written only from facts in the saved resume.
- **AI bullet rewriter** - `POST /api/analyses/rewrite-bullet`, three truthful rewrites with `[X%]` placeholders for numbers.
- **Stats strip and two-column layout** - totals across scans, and an Analyze page that uses the full width.
- **Job tracker** - a board (Saved, Applied, Interview, Offer, Rejected) for the jobs you apply to, each optionally linked to the resume scan you used. `GET/POST/PUT/DELETE /api/applications`; every record is scoped to the logged-in user.
- **Admin panel** - an `ADMIN` role (enforced on `/api/admin/**` in Spring Security) with usage stats and keyword-bank management. Set `ADMIN_EMAIL` and `ADMIN_PASSWORD` to create or promote the admin at startup; nothing is created if they are unset.
- **Rate limiting and scan reuse** - each user gets `AI_REQUESTS_PER_HOUR` (default 20) AI requests per hour, answered with HTTP 429 and a wait time. Re-scanning an identical resume + role + job description returns the saved result instead of calling the AI.
- **Role autocomplete, score simulator, PDF report** - role suggestions from `GET /api/roles`; a "what if I add these keywords" estimate; and a "Download report" button that prints a clean report you can save as PDF.
- **CI** - `.github/workflows/ci.yml` runs `mvn test` and the frontend build on every push.
- **Progress trend + compare** - History charts AI / ATS / keyword scores over time, and any two scans can be compared with score deltas and keywords gained or lost.

The ATS and JD checks are computed from the stored resume text, so they work even when the Gemini free tier is busy. The new nullable `job_description` column is added automatically by `ddl-auto=update`.

## Architecture

```
┌─────────────┐      JWT-authenticated REST      ┌──────────────────┐      ┌───────────┐
│   React     │ ───────────────────────────────▶ │   Spring Boot     │ ───▶ │  MySQL    │
│  (Tailwind) │ ◀─────────────────────────────── │   backend         │      └───────────┘
└─────────────┘                                   │  (controllers /   │
                                                   │   services /      │      ┌───────────┐
                                                   │   repositories)   │ ───▶ │  Gemini   │
                                                   └──────────────────┘      │  API      │
                                                                              └───────────┘
```

- **Auth:** Spring Security + JWT. Passwords hashed with BCrypt, never stored in plain text. Registration enforces a custom `@StrongPassword` validator (8-72 chars, upper, lower, digit, special, no spaces), mirrored by a live checklist on the register form.
- **Validation:** Jakarta Bean Validation on the backend (source of truth); mirrored client-side
  in React for instant feedback. Structured JSON errors (400/401/409) instead of stack traces.
- **AI integration:** the backend calls Google's Gemini API from the server only - the API
  key never reaches the browser. The model is asked to return structured JSON (score,
  strengths, weaknesses, suggestions), which is validated before being stored.
- **File upload:** resumes can be pasted as text or uploaded as PDF/DOCX. Text is extracted
  server-side with Apache PDFBox (PDF) and Apache POI (DOCX), then run through the same
  validation and analysis pipeline as pasted text - max 5MB per file.
- **Keyword match:** computed deterministically against a per-role keyword bank in MySQL —
  independent of the AI call, giving an objective, explainable second score.

## Project layout

```
ai-resume-analyzer/
├── backend/     Spring Boot API (Java 21, Maven)
├── frontend/    React + Vite + Tailwind SPA
└── docker-compose.yml
```

## Getting a free API key (no card, nothing to install)

1. Go to **https://aistudio.google.com** and sign in with any Google account.
2. Click **"Get API key"** → **"Create API key"**. No credit card, no billing setup.
3. Copy the key (starts with `AIza...`).

That's it — the free tier gives you a generous daily quota on Gemini's Flash-class models,
which is plenty for testing and demoing this project. One thing worth knowing: on the free
tier, Google's terms allow request data to be used to improve their products. If that
matters to you, check the current terms at https://ai.google.dev/gemini-api/terms before
sending sensitive resume content, or use a paid-tier key instead.

## Option A: Run everything with Docker (recommended)

1. Copy the env file and fill in real values:
   ```bash
   cp backend/.env.example .env
   ```
   Edit `.env` in the project root and set at minimum:
   - `JWT_SECRET` — any long random string
   - `DB_PASSWORD` — a MySQL root password of your choice
   - `GEMINI_API_KEY` — the free key from the steps above

2. From the project root:
   ```bash
   docker compose up --build
   ```

3. Open:
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8080/api

## Option B: Run locally without Docker

### 1. Database
Install MySQL locally and create the database (or let the app create it):
```sql
CREATE DATABASE resume_analyzer;
```

### 2. Backend
```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD=your_local_mysql_password
export JWT_SECRET=some-long-random-string
export GEMINI_API_KEY=AIza-your-free-key-here
export FRONTEND_ORIGIN=http://localhost:5173

./mvnw spring-boot:run
```
The API starts on `http://localhost:8080`. On first boot it auto-creates tables
(`spring.jpa.hibernate.ddl-auto=update`) and seeds a starter keyword bank for a
few roles (Backend Developer, Frontend Developer, Full Stack Developer, Data Analyst)
via `DataSeeder`.

Watch the startup logs for:
```
AI analysis backed by Gemini API. Configured model: 'gemini-2.5-flash' (falls back through [...] if unavailable).
```
Google renames/retires its free-tier Flash models every few weeks, so the backend
automatically retries through a small list of known-current model names if the configured
one 404s (you'll see a log line noting the fallback, plus a suggestion for what to set
`GEMINI_MODEL` to going forward). If every candidate fails, the error message points you to
https://ai.google.dev/gemini-api/docs/models to find a current name.

If the log instead warns that `GEMINI_API_KEY is not set`, the variable isn't reaching
the process - see the note on environment variables below.

> No Maven installed? Run `mvn -N io.takari:maven:wrapper` once inside `backend/`
> to generate the `mvnw` wrapper, or just use your local `mvn spring-boot:run`.

### 3. Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
The app starts on `http://localhost:5173`.

## A note on environment variables

`export` only applies to the terminal session it's run in. If you open a new terminal tab
to run `./mvnw spring-boot:run`, the variable won't be there unless you `export` it again in
that tab too. The safest one-liner, which avoids this entirely:
```bash
GEMINI_API_KEY=AIza-your-key ./mvnw spring-boot:run
```
If you're launching from an IDE (IntelliJ, VS Code, etc.), add the variable to the run
configuration's environment variables directly - IDE run configs don't inherit variables
exported in a terminal.

## Adding more roles to the keyword bank

Keywords live in the `role_keywords` table (`role`, `keyword` columns). To add a
new role, either insert rows directly in MySQL, or extend the `SEED_KEYWORDS` map
in `backend/src/main/java/com/resumeanalyzer/config/DataSeeder.java` before first boot.

## Troubleshooting

**`Public Key Retrieval is not allowed` on startup** — MySQL 8's default `caching_sha2_password`
auth plugin needs to fetch an RSA public key during the handshake, and the JDBC driver won't do
that automatically unless explicitly permitted. Already fixed in `application.properties` via
`allowPublicKeyRetrieval=true` on the JDBC URL — if you changed the URL yourself, make sure that
flag is still there.

**`AI analysis is not configured on this server`** — `GEMINI_API_KEY` isn't reaching the backend
process. The safest way to set it: `GEMINI_API_KEY=your-key ./mvnw spring-boot:run` on one line,
which avoids any issue with `export` not carrying over between terminal sessions or IDE run
configs not inheriting shell variables.

**`AI service authentication failed`** — the key itself is likely invalid, revoked, or has stray
whitespace. Test it directly: `https://generativelanguage.googleapis.com/v1beta/models?key=YOUR_KEY`
in a browser should return a JSON list of models, not an error.

**`No configured AI model was found`** — every model in the fallback chain 404'd. Check
`https://ai.google.dev/gemini-api/docs/models` for current model names and update `GEMINI_MODEL`
or the `FALLBACK_MODELS` list in `AiAnalysisService.java`.

**Keyword match shows 0% for a role you know is supported** — the target-role field is free
text; the app tries an exact match first, then falls back to the closest seeded role by word
overlap. If your phrasing is too far from any seeded role (see `DataSeeder.java` for the full
list), it'll genuinely show 0% with a note explaining that no keyword bank exists yet - the AI
score above it is unaffected.

**Uploaded resume file fails to analyze** — check the specific error message returned: password-protected
PDFs, scanned image-only PDFs (no extractable text layer), corrupted files, and old `.doc` (not `.docx`)
files are all rejected with a clear reason. Files over 5MB are also rejected - paste the text directly
as a fallback for any of these.

**`NoClassDefFoundError: LiteWebJarsResourceResolver` on startup** — this means the `springdoc-openapi`
version got bumped to 2.7.0+ (it moved to `webjars-locator-lite` in preparation for Spring Boot 3.4,
which requires a class that doesn't exist in Spring Boot 3.3.4's Spring Framework version). Keep it
pinned to `2.6.0`, the last version before that migration, unless you also upgrade Spring Boot to 3.4+.

**`AI service authentication failed` even though the key works** — check the actual log line above that
message. If it shows a `400 BAD_REQUEST` from Gemini (not 401/403), that is not an auth problem - it means
a specific model in the fallback chain rejected a request field. This has been fixed to fall through to
the next model automatically rather than failing immediately; if you still see it after updating, the log
will show the real response body from Gemini for the actual cause.

## API documentation

Interactive Swagger UI is available once the backend is running:
**http://localhost:8080/swagger-ui.html**

Click "Authorize" and paste a JWT (from `/api/auth/login` or `/api/auth/register`) to try
protected endpoints directly from the browser. The raw OpenAPI spec is at `/v3/api-docs`.

## Running tests

```bash
cd backend
./mvnw test
```

Covers the deterministic keyword-matching logic (exact match, word-boundary matching so
"java" doesn't false-positive on "javascript", the fuzzy fallback for near-miss role names,
and the no-match case) and the analysis orchestration (`AnalysisService`), including that
what gets persisted always matches what the API response claims.

## API summary

| Method | Endpoint              | Auth required | Description                          |
|--------|-----------------------|---------------|---------------------------------------|
| POST   | `/api/auth/register`  | No            | Create an account, returns JWT        |
| POST   | `/api/auth/login`     | No            | Log in, returns JWT                   |
| POST   | `/api/analyses`       | Yes (Bearer)  | Submit resume text + role for analysis|
| POST   | `/api/analyses/upload`| Yes (Bearer)  | Submit a resume PDF/DOCX file + role for analysis (multipart)|
| GET    | `/api/analyses`       | Yes (Bearer)  | List the user's past analyses         |

- `GET /api/roles`, `/api/applications`, `/api/admin/**` (ADMIN only).
- `POST /api/analyses/{id}/interview-prep` - AI interview questions for a saved analysis.
- `POST /api/analyses` and `/upload` accept an optional `jobDescription`.

## Security notes

- `JWT_SECRET` and `GEMINI_API_KEY` are read from environment variables only — never
  hardcoded, never committed (`.env` is gitignored).
- CORS is restricted to the configured `FRONTEND_ORIGIN` — no wildcard origins.
- Passwords are hashed with salted BCrypt before persistence.
- All protected endpoints require a valid, non-expired JWT; the frontend's Axios
  interceptor automatically redirects to `/login` on a 401.

## If the free tier's rate limit becomes a problem

Gemini's free tier is generous enough for a portfolio project (development + demoing to
recruiters), but it is rate-limited by design. If you ever need higher limits or want to
remove the "may be used to improve Google's products" caveat, you can either enable
billing on the same Google Cloud project (still very cheap per request) or switch providers
entirely. Either way, only `AiAnalysisService`
(`backend/src/main/java/com/resumeanalyzer/service/AiAnalysisService.java`) needs to
change — the rest of the app (auth, validation, keyword matching, persistence) is unaffected.

## Production deployment

The included Dockerfiles are designed for platforms like Render:
- `backend/Dockerfile` — multi-stage Maven build → slim JRE runtime image
- `frontend/Dockerfile` — multi-stage Vite build → nginx static serving with SPA fallback

Set the same environment variables (`JWT_SECRET`, `GEMINI_API_KEY`, `DB_*`,
`FRONTEND_ORIGIN`, `VITE_API_BASE_URL`) in your hosting platform's dashboard rather
than in code.
