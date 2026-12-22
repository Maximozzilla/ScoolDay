const test = require("node:test");
const assert = require("node:assert/strict");
const http = require("node:http");
const { createApp } = require("../src/app");
const { createDb } = require("../src/db");

function startServer() {
  const db = createDb(":memory:");
  const app = createApp(db);
  const server = http.createServer(app);
  return new Promise((resolve) => {
    server.listen(0, () => {
      const { port } = server.address();
      resolve({ server, base: `http://127.0.0.1:${port}` });
    });
  });
}

async function json(url, options = {}) {
  const res = await fetch(url, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
  });
  const body = await res.json().catch(() => null);
  return { status: res.status, body };
}

test("register -> login -> game result -> me flow", async (t) => {
  const { server, base } = await startServer();
  t.after(() => server.close());

  // Register a new student
  const reg = await json(`${base}/api/auth/register`, {
    method: "POST",
    body: JSON.stringify({ name: "Amina", pin: "4242" }),
  });
  assert.equal(reg.status, 201);
  assert.equal(reg.body.name, "Amina");
  assert.equal(reg.body.totalXp, 0);
  assert.equal(reg.body.level, 1);
  assert.ok(reg.body.token);

  // Duplicate name is rejected
  const dup = await json(`${base}/api/auth/register`, {
    method: "POST",
    body: JSON.stringify({ name: "Amina", pin: "1111" }),
  });
  assert.equal(dup.status, 409);

  // Login with correct PIN works
  const login = await json(`${base}/api/auth/login`, {
    method: "POST",
    body: JSON.stringify({ name: "Amina", pin: "4242" }),
  });
  assert.equal(login.status, 200);
  const token = login.body.token;

  // Login with wrong PIN fails
  const badLogin = await json(`${base}/api/auth/login`, {
    method: "POST",
    body: JSON.stringify({ name: "Amina", pin: "0000" }),
  });
  assert.equal(badLogin.status, 401);

  // Unauthenticated access to /me is rejected
  const noAuth = await json(`${base}/api/me`);
  assert.equal(noAuth.status, 401);

  // Authenticated /me works
  const me = await json(`${base}/api/me`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  assert.equal(me.status, 200);
  assert.equal(me.body.totalXp, 0);

  // Post a game result, accumulates XP and derives level
  const result1 = await json(`${base}/api/game-results`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
    body: JSON.stringify({
      gameRoute: "addition",
      score: 5,
      correctAnswers: 5,
      totalQuestions: 5,
      xpEarned: 50,
    }),
  });
  assert.equal(result1.status, 201);
  assert.equal(result1.body.totalXp, 50);
  assert.equal(result1.body.level, 1);

  // A second result crosses the level-2 threshold (100 XP)
  const result2 = await json(`${base}/api/game-results`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
    body: JSON.stringify({
      gameRoute: "subtraction",
      score: 5,
      correctAnswers: 5,
      totalQuestions: 5,
      xpEarned: 50,
    }),
  });
  assert.equal(result2.status, 201);
  assert.equal(result2.body.totalXp, 100);
  assert.equal(result2.body.level, 2);

  // History reflects both results, most recent first
  const history = await json(`${base}/api/me/history`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  assert.equal(history.status, 200);
  assert.equal(history.body.length, 2);
  assert.equal(history.body[0].gameRoute, "subtraction");
  assert.equal(history.body[1].gameRoute, "addition");

  // Invalid game-result payload is rejected
  const badResult = await json(`${base}/api/game-results`, {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
    body: JSON.stringify({ gameRoute: "addition", correctAnswers: 6, totalQuestions: 5, score: 6, xpEarned: 10 }),
  });
  assert.equal(badResult.status, 400);

  // Invalid/garbage token is rejected
  const badToken = await json(`${base}/api/me`, {
    headers: { Authorization: "Bearer not-a-real-token" },
  });
  assert.equal(badToken.status, 401);
});

test("register validation rejects bad input", async (t) => {
  const { server, base } = await startServer();
  t.after(() => server.close());

  const shortName = await json(`${base}/api/auth/register`, {
    method: "POST",
    body: JSON.stringify({ name: "A", pin: "1234" }),
  });
  assert.equal(shortName.status, 400);

  const badPin = await json(`${base}/api/auth/register`, {
    method: "POST",
    body: JSON.stringify({ name: "Zayed", pin: "12" }),
  });
  assert.equal(badPin.status, 400);
});
