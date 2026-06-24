import { authHeaders, BASE_URL } from "./auth";

async function handle(res) {
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.message || `Request failed: ${res.status}`);
  }
  return res.status === 204 ? null : res.json();
}

// Stocks
export const listStocks = (params = {}) =>
  fetch(`${BASE_URL}/stocks?${new URLSearchParams(params)}`, { headers: authHeaders() }).then(handle);

// Watchlists
export const listWatchlists = () =>
  fetch(`${BASE_URL}/watchlists`, { headers: authHeaders() }).then(handle);

export const createWatchlist = (name, symbols) =>
  fetch(`${BASE_URL}/watchlists`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ name, symbols }),
  }).then(handle);

export const updateWatchlist = (id, payload) =>
  fetch(`${BASE_URL}/watchlists/${id}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(payload),
  }).then(handle);

export const deleteWatchlist = (id) =>
  fetch(`${BASE_URL}/watchlists/${id}`, { method: "DELETE", headers: authHeaders() }).then(handle);

// Orders
export const listOrders = () =>
  fetch(`${BASE_URL}/orders`, { headers: authHeaders() }).then(handle);

export const placeOrder = (payload) =>
  fetch(`${BASE_URL}/orders`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(payload),
  }).then(handle);

export const cancelOrder = (id) =>
  fetch(`${BASE_URL}/orders/${id}/cancel`, { method: "POST", headers: authHeaders() }).then(handle);

// Portfolio
export const getPortfolio = () =>
  fetch(`${BASE_URL}/portfolio`, { headers: authHeaders() }).then(handle);

// Analytics
export const getDailyStats = () =>
  fetch(`${BASE_URL}/analytics/daily`, { headers: authHeaders() }).then(handle);

// Admin
export const listAdminUsers = () =>
  fetch(`${BASE_URL}/admin/users`, { headers: authHeaders() }).then(handle);

export const changeUserRole = (id, newRole) =>
  fetch(`${BASE_URL}/admin/users/${id}/role`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify({ newRole }),
  }).then(handle);

export const createStock = (payload) =>
  fetch(`${BASE_URL}/admin/stocks`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(payload),
  }).then(handle);

export const deleteStock = (id) =>
  fetch(`${BASE_URL}/admin/stocks/${id}`, { method: "DELETE", headers: authHeaders() }).then(handle);
