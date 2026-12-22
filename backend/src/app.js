const express = require("express");
const cors = require("cors");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const { levelForXp } = require("./level");

const JWT_SECRET = process.env.SCOOLDAY_JWT_SECRET || "dev-secret-change-me";
const PIN_PATTERN = /^\d{4,6}$/;

function createApp(db) {
  const app = express();
  app.use(cors());
  app.use(express.json());

  const insertStudent = db.prepare(
    "INSERT INTO students (name, pin_hash) VALUES (?, ?)"
  );
  const findByName = db.prepare("SELECT * FROM students WHERE name = ?");
  const findById = db.prepare("SELECT * FROM students WHERE id = ?");
  const addXp = db.prepare(
    "UPDATE students SET total_xp = total_xp + ? WHERE id = ?"
  );
  const insertResult = db.prepare(
    `INSERT INTO game_results
       (student_id, game_route, score, correct_answers, total_questions, xp_earned)
     VALUES (?, ?, ?, ?, ?, ?)`
  );
  const historyForStudent = db.prepare(
    `SELECT id, game_route AS gameRoute, score, correct_answers AS correctAnswers,
            total_questions AS totalQuestions, xp_earned AS xpEarned, played_at AS playedAt
     FROM game_results WHERE student_id = ? ORDER BY played_at DESC, id DESC LIMIT 50`
  );

  function issueToken(student) {
    return jwt.sign({ sub: student.id, name: student.name }, JWT_SECRET, {
      expiresIn: "180d",
    });
  }

  function studentSummary(student) {
    return {
      studentId: student.id,
      name: student.name,
      totalXp: student.total_xp,
      level: levelForXp(student.total_xp),
    };
  }

  // --- Auth ---

  app.post("/api/auth/register", (req, res) => {
    const { name, pin } = req.body || {};
    if (typeof name !== "string" || name.trim().length < 2 || name.trim().length > 40) {
      return res.status(400).json({ error: "Name must be 2-40 characters." });
    }
    if (typeof pin !== "string" || !PIN_PATTERN.test(pin)) {
      return res.status(400).json({ error: "PIN must be 4-6 digits." });
    }
    const trimmedName = name.trim();
    if (findByName.get(trimmedName)) {
      return res.status(409).json({ error: "That name is already taken. Try logging in instead." });
    }

    const pinHash = bcrypt.hashSync(pin, 10);
    const info = insertStudent.run(trimmedName, pinHash);
    const student = findById.get(info.lastInsertRowid);

    res.status(201).json({ token: issueToken(student), ...studentSummary(student) });
  });

  app.post("/api/auth/login", (req, res) => {
    const { name, pin } = req.body || {};
    if (typeof name !== "string" || typeof pin !== "string") {
      return res.status(400).json({ error: "Name and PIN are required." });
    }
    const student = findByName.get(name.trim());
    if (!student || !bcrypt.compareSync(pin, student.pin_hash)) {
      return res.status(401).json({ error: "Incorrect name or PIN." });
    }

    res.json({ token: issueToken(student), ...studentSummary(student) });
  });

  // --- Auth middleware ---

  function requireAuth(req, res, next) {
    const header = req.headers.authorization || "";
    const token = header.startsWith("Bearer ") ? header.slice(7) : null;
    if (!token) return res.status(401).json({ error: "Missing bearer token." });

    try {
      const payload = jwt.verify(token, JWT_SECRET);
      const student = findById.get(payload.sub);
      if (!student) return res.status(401).json({ error: "Student no longer exists." });
      req.student = student;
      next();
    } catch {
      return res.status(401).json({ error: "Invalid or expired token." });
    }
  }

  // --- Progress ---

  app.get("/api/me", requireAuth, (req, res) => {
    res.json(studentSummary(req.student));
  });

  app.get("/api/me/history", requireAuth, (req, res) => {
    res.json(historyForStudent.all(req.student.id));
  });

  app.post("/api/game-results", requireAuth, (req, res) => {
    const { gameRoute, score, correctAnswers, totalQuestions, xpEarned } = req.body || {};

    const isNonNegInt = (v) => Number.isInteger(v) && v >= 0;
    if (
      typeof gameRoute !== "string" ||
      gameRoute.trim().length === 0 ||
      !isNonNegInt(score) ||
      !isNonNegInt(correctAnswers) ||
      !isNonNegInt(totalQuestions) ||
      !isNonNegInt(xpEarned) ||
      correctAnswers > totalQuestions
    ) {
      return res.status(400).json({ error: "Invalid game result payload." });
    }

    insertResult.run(
      req.student.id,
      gameRoute.trim(),
      score,
      correctAnswers,
      totalQuestions,
      xpEarned
    );
    addXp.run(xpEarned, req.student.id);

    const updated = findById.get(req.student.id);
    res.status(201).json(studentSummary(updated));
  });

  app.get("/health", (_req, res) => res.json({ status: "ok" }));

  return app;
}

module.exports = { createApp };
