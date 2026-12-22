# Skool Backend (minimal progress API)

A small Node.js/Express service that does exactly one job: remember each student's
XP/level and a history of their game scores, so progress survives closing and reopening
the Skool Android app. Questions and games themselves still live entirely in the app —
this service never sees game content, only results.

## Requirements

- Node.js 18+ (tested on Node 22)

## Run it

```bash
npm install
npm start
```

The server listens on `http://localhost:4000` by default (override with the `PORT` env
var) and creates a `skool.db` SQLite file next to this folder on first run.

To point the Android emulator at a backend running on your machine, use
`http://10.0.2.2:4000/` as the base URL (that's the emulator's alias for the host's
`localhost`). A physical device needs your machine's LAN IP instead, and both devices
need to be on the same network.

## Run the tests

```bash
npm test
```

Runs against an in-memory database, no server needed.

## API

All request/response bodies are JSON.

| Method | Path                  | Auth | Body                                                              | Notes |
|--------|-----------------------|------|--------------------------------------------------------------------|-------|
| POST   | `/api/auth/register`  | no   | `{ name, pin }`                                                    | `pin` is 4-6 digits. Returns `{ token, studentId, name, totalXp, level }`. |
| POST   | `/api/auth/login`     | no   | `{ name, pin }`                                                    | Same response shape as register. |
| GET    | `/api/me`             | yes  | —                                                                   | Current `{ studentId, name, totalXp, level }`. |
| GET    | `/api/me/history`     | yes  | —                                                                   | Last 50 game results, most recent first. |
| POST   | `/api/game-results`   | yes  | `{ gameRoute, score, correctAnswers, totalQuestions, xpEarned }`   | Adds `xpEarned` to the student's total and stores the result. Returns the updated `{ studentId, name, totalXp, level }`. |

Auth is a `Authorization: Bearer <token>` header, where `<token>` comes from register/login.

Level is derived from XP, not stored independently: `level = floor(totalXp / 100) + 1`.

## What's deliberately not here

Per the current scope, this service does not implement: teacher/admin accounts or
dashboards, a question bank, adaptive difficulty, badges, streaks, coins, or
leaderboards. Those are documented in the app's full long-term plan but are future
phases, not part of this minimal progress API.

## Configuration

- `PORT` — port to listen on (default `4000`).
- `SKOOL_DB_PATH` — path to the SQLite file (default `skool.db` next to this project).
- `SKOOL_JWT_SECRET` — secret used to sign auth tokens. **Set this to a real random
  value before using this anywhere beyond your own machine** — it defaults to a
  well-known dev value.
