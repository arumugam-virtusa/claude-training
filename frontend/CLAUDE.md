# CLAUDE.md — frontend

React frontend providing the customer and admin UI surfaces. Counts toward the "Frontend evidence" item
in rubric §7.2 and is the target of Playwright MCP UI validation in §7.1.

## Module-Specific Rules

- At least one responsive layout is required (rubric §7.2) — verify at minimum a desktop (1280px) and
  mobile (375px) viewport render sensibly for the portfolio and order-placement screens, since those are
  the two most layout-sensitive pages (tables + forms).
- Never call the backend with a client-side computed price/quantity total used for anything beyond
  display — all authoritative money math happens server-side (NFR-01). The frontend may *display* a
  computed estimate (e.g. "estimated cost" while typing an order) but the actual order submission relies
  on server-side validation, never trusts the client's number.
- API base URL and any environment-specific config comes from `.env` / build-time config, never
  hardcoded inline in components.

## Structure

```
frontend/src/
  api/          # typed API client functions, one file per backend module
  components/   # shared UI components
  pages/        # route-level pages (Login, Register, Catalog, Watchlists, Orders, Portfolio, AdminUsers, AdminCatalog)
  hooks/        # custom React hooks (useAuth, useOrders, etc.)
```
