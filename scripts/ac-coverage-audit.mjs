#!/usr/bin/env node
/**
 * scripts/ac-coverage-audit.mjs
 *
 * Programmatic Claude Agent SDK usage (rubric §7.1: "at least one programmatic Claude Agent SDK
 * usage in scripts/"). This is the headless/CI-runnable counterpart to the interactive
 * /ac-coverage-report custom command (.claude/commands/ac-coverage-report.md) — same intent
 * (cross-reference every AC-NN in specs/ against AC-tagged tests), but invoked as a script
 * rather than inside an interactive Claude Code session, so it can run in CI without a human
 * driving the conversation.
 *
 * Requires: @anthropic-ai/claude-agent-sdk, and ANTHROPIC_API_KEY in the environment.
 * Usage: node scripts/ac-coverage-audit.mjs
 */

import { query } from "@anthropic-ai/claude-agent-sdk";
import { readdirSync, readFileSync } from "node:fs";
import path from "node:path";

const SPECS_DIR = "specs";
const TEST_DIR = "src/test/java";

function readAllSpecText() {
  return readdirSync(SPECS_DIR)
    .filter((f) => f.endsWith(".md"))
    .map((f) => `--- ${f} ---\n${readFileSync(path.join(SPECS_DIR, f), "utf-8")}`)
    .join("\n\n");
}

function readAllTestFilenames(dir, acc = []) {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      readAllTestFilenames(full, acc);
    } else if (entry.name.endsWith(".java")) {
      acc.push(full);
    }
  }
  return acc;
}

async function main() {
  const specText = readAllSpecText();
  const testFiles = readAllTestFilenames(TEST_DIR);
  const testSummaries = testFiles
    .map((f) => `${f}:\n${readFileSync(f, "utf-8").slice(0, 4000)}`)
    .join("\n\n---\n\n");

  const prompt = `You are auditing AC (Acceptance Criteria) test coverage for the MarketScope
capstone project. Below are the full feature specs (containing AC-NN identifiers) followed by
the contents of every test file in the repository.

Produce a markdown table: AC ID | Covered? (yes/no) | Test file(s) | Notes.
Flag any AC ID with zero matching @Tag or @DisplayName reference as a gap requiring attention.
Do not invent AC IDs that aren't in the specs. Be concise.

=== SPECS ===
${specText}

=== TEST FILES ===
${testSummaries}`;

  console.log("Running AC coverage audit via Claude Agent SDK...\n");

  for await (const message of query({
    prompt,
    options: {
      model: "claude-sonnet-4-6",
      maxTurns: 1,
    },
  })) {
    if (message.type === "assistant") {
      for (const block of message.message.content) {
        if (block.type === "text") {
          process.stdout.write(block.text);
        }
      }
    }
  }
}

main().catch((err) => {
  console.error("AC coverage audit failed:", err);
  process.exitCode = 1;
});
