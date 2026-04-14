# ParkQuest API Tests

REST Assured integration test suite for the **ParkQuest NestJS backend API**.  
Tests are auto-generated from the real controllers — no mock endpoints.

---

## Endpoints Under Test

| Method | Path                    | Auth         |
|--------|-------------------------|--------------|
| GET    | `/`                     | Public       |
| GET    | `/health`               | Public       |
| GET    | `/quests`               | Public       |
| GET    | `/achievements`         | Public       |
| GET    | `/me/bootstrap`         | Bearer token |
| POST   | `/achievements/attempt` | Bearer token |
| POST   | `/identity/claim-guest` | Bearer + X-Guest-Id header |
| POST   | `/sync/events`          | Bearer token |

---

## Requirements

- Java 17+
- Maven 3.8+
- A running instance of `parkquest-api` (local or remote)
- A valid Firebase ID token for the protected endpoint tests

---

## Setup

1. Copy `.env.example` to `.env` (`.env` is gitignored):
   ```bash
   cp .env.example .env
   ```

2. Fill in `.env`:
   ```
   BASE_URL=http://localhost:3000
   BEARER_TOKEN=<your Firebase ID token>
   GUEST_ID=guest_<your local guest UUID>
   ```

3. Start the backend:
   ```bash
   cd ../parkquest-api
   npm run start:dev
   ```

---

## Running Tests

**All tests:**
```bash
mvn test -DBASE_URL=http://localhost:3000 -DBEARER_TOKEN=<token>
```

**Single class:**
```bash
mvn test -Dtest=MeApiTest -DBASE_URL=http://localhost:3000 -DBEARER_TOKEN=<token>
```

Alternatively, export env vars and run without `-D` flags:
```bash
export BASE_URL=http://localhost:3000
export BEARER_TOKEN=eyJhbGc...
mvn test
```

---

## How to Get a BEARER_TOKEN

1. Sign in to the ParkQuest iOS app (Google or Apple).
2. In Xcode, set a breakpoint after `Auth.auth().currentUser?.getIDToken(...)` or use the Debug screen.
3. Copy the printed token from the Xcode console.

Tokens expire after **1 hour** — generate a fresh one before each test run.

---

## ⚠️ Security Warning

- **Never commit real tokens or credentials.**
- `.env` is listed in `.gitignore` — keep secrets there only.
- `BEARER_TOKEN` and `GUEST_ID` must always be injected at runtime via env vars.
