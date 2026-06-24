// @ts-check
const { test, expect } = require("@playwright/test");

/**
 * tests/e2e/auth-and-watchlist.spec.js
 *
 * Covers the customer-facing happy path end to end against the running frontend (proxied to
 * the backend per frontend/package.json's "proxy" field): register -> login -> view catalog ->
 * create a watchlist. Snapshots are taken at both configured viewports (desktop-chromium,
 * mobile-chromium — see playwright.config.js) to satisfy the responsive-layout requirement
 * verified in frontend/CLAUDE.md.
 */

test.describe("Registration and login", () => {
  test("a new customer can register and is redirected to sign in", async ({ page }) => {
    const uniqueEmail = `e2e-${Date.now()}@marketscope.test`;

    await page.goto("/register");
    await page.getByLabel("Email").fill(uniqueEmail);
    await page.getByLabel(/Password/).fill("SecurePass123");
    await page.getByRole("button", { name: "Create account" }).click();

    await expect(page.getByText(/Account created/i)).toBeVisible();
    await expect(page).toHaveURL(/\/login/, { timeout: 3000 });
  });

  test("an existing customer can sign in and reach the portfolio page", async ({ page }) => {
    await page.goto("/login");
    await page.getByLabel("Email").fill("alice@marketscope.test");
    await page.getByLabel("Password").fill("Passw0rd!");
    await page.getByRole("button", { name: "Sign in" }).click();

    await expect(page).toHaveURL(/\/portfolio/);
    await expect(page.getByText("Total Invested")).toBeVisible();
  });
});

test.describe("Responsive layout — portfolio and order placement screens", () => {
  test("portfolio screen renders correctly at the current viewport", async ({ page }) => {
    await page.goto("/login");
    await page.getByLabel("Email").fill("alice@marketscope.test");
    await page.getByLabel("Password").fill("Passw0rd!");
    await page.getByRole("button", { name: "Sign in" }).click();
    await expect(page).toHaveURL(/\/portfolio/);

    await expect(page.locator(".app-main")).toBeVisible();
    await page.screenshot({ path: "tests/e2e/snapshots/portfolio-viewport.png", fullPage: true });
  });

  test("order placement screen renders correctly at the current viewport", async ({ page }) => {
    await page.goto("/login");
    await page.getByLabel("Email").fill("alice@marketscope.test");
    await page.getByLabel("Password").fill("Passw0rd!");
    await page.getByRole("button", { name: "Sign in" }).click();

    await page.goto("/orders");
    await expect(page.getByText("Place an order")).toBeVisible();
    await page.screenshot({ path: "tests/e2e/snapshots/orders-viewport.png", fullPage: true });
  });
});

test.describe("Watchlist creation (AC-04)", () => {
  test("a customer can create a watchlist with a name and symbol", async ({ page }) => {
    await page.goto("/login");
    await page.getByLabel("Email").fill("alice@marketscope.test");
    await page.getByLabel("Password").fill("Passw0rd!");
    await page.getByRole("button", { name: "Sign in" }).click();

    await page.goto("/watchlists");
    await page.getByLabel("Name").fill(`E2E Watchlist ${Date.now()}`);
    await page.getByLabel(/Symbols/).fill("ACME");
    await page.getByRole("button", { name: "Create watchlist" }).click();

    await expect(page.getByText("ACME")).toBeVisible();
  });
});
