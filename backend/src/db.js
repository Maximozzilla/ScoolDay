const path = require("path");
const Database = require("better-sqlite3");

// DB file lives next to this project by default; override with SKOOL_DB_PATH
// (tests pass ":memory:" for an isolated in-memory database).
const DB_PATH = process.env.SKOOL_DB_PATH || path.join(__dirname, "..", "skool.db");

function createDb(dbPath = DB_PATH) {
  const db = new Database(dbPath);
  db.pragma("journal_mode = WAL");

  db.exec(`
    CREATE TABLE IF NOT EXISTS students (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      name TEXT NOT NULL UNIQUE,
      pin_hash TEXT NOT NULL,
      total_xp INTEGER NOT NULL DEFAULT 0,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    CREATE TABLE IF NOT EXISTS game_results (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      student_id INTEGER NOT NULL REFERENCES students(id),
      game_route TEXT NOT NULL,
      score INTEGER NOT NULL,
      correct_answers INTEGER NOT NULL,
      total_questions INTEGER NOT NULL,
      xp_earned INTEGER NOT NULL,
      played_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    CREATE INDEX IF NOT EXISTS idx_game_results_student ON game_results(student_id);
  `);

  return db;
}

module.exports = { createDb, DB_PATH };
