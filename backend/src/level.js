// Simple, deterministic level curve: every 100 XP is a new level, starting at level 1.
function levelForXp(totalXp) {
  return Math.floor(Math.max(0, totalXp) / 100) + 1;
}

function xpForNextLevel(totalXp) {
  const currentLevel = levelForXp(totalXp);
  return currentLevel * 100;
}

module.exports = { levelForXp, xpForNextLevel };
