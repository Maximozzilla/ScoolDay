const { createApp } = require("./app");
const { createDb } = require("./db");

const PORT = process.env.PORT || 4000;

const db = createDb();
const app = createApp(db);

app.listen(PORT, () => {
  console.log(`Skool backend listening on http://localhost:${PORT}`);
});
