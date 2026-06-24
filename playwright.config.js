// @ts-check
const { defineConfig, devices } = require("@playwright/test");

/**
 * Playwright config for MarketScope's UI validation suite (rubric §7.4: "Playwright (or
 * equivalent) for UI validation with at least one snapshot directory"). Also the test runner
 * driven by the evaluator agent via the Playwright MCP server configured in .mcp.json.
 */
module.exports = defineConfig({
  testDir: "./tests/e2e",
  snapshotDir: "./tests/e2e/snapshots",
  fullyParallel: true,
  retries: 1,
  use: {
    baseURL: "http://localhost:3000",
    trace: "on-first-retry",
  },
  projects: [
    {
      name: "desktop-chromium",
      use: { ...devices["Desktop Chrome"], viewport: { width: 1280, height: 800 } },
    },
    {
      name: "mobile-chromium",
      use: { ...devices["Pixel 5"] }, // 393x851 — the second responsive breakpoint, per frontend/CLAUDE.md
    },
  ],
});
