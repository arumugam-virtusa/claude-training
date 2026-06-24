import React, { useEffect, useState } from "react";
import { listAdminUsers, changeUserRole, createStock } from "../api/marketscope";

export default function AdminPage() {
  const [users, setUsers] = useState([]);
  const [stockForm, setStockForm] = useState({ symbol: "", companyName: "", sector: "", exchange: "", initialQuote: "" });
  const [error, setError] = useState(null);

  function refreshUsers() {
    listAdminUsers().then(setUsers).catch(() => setError("Could not load users."));
  }

  useEffect(refreshUsers, []);

  async function handleRoleChange(id, newRole) {
    setError(null);
    try {
      await changeUserRole(id, newRole); // AC-02: audited with actor + timestamp server-side
      refreshUsers();
    } catch (err) {
      setError(err.message || "Could not change role — this may be the last remaining admin.");
    }
  }

  async function handleCreateStock(e) {
    e.preventDefault();
    setError(null);
    try {
      await createStock(stockForm);
      setStockForm({ symbol: "", companyName: "", sector: "", exchange: "", initialQuote: "" });
    } catch (err) {
      setError(err.message || "Could not create symbol — it may already exist.");
    }
  }

  return (
    <div>
      <h2>Admin</h2>
      {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Users</h3>
        <table>
          <thead><tr><th>Email</th><th>Role</th><th>Status</th><th></th></tr></thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.email}</td>
                <td>{u.role}</td>
                <td>{u.status}</td>
                <td>
                  {u.role === "CUSTOMER" ? (
                    <button className="secondary" onClick={() => handleRoleChange(u.id, "ADMIN")}>Promote to ADMIN</button>
                  ) : (
                    <button className="secondary" onClick={() => handleRoleChange(u.id, "CUSTOMER")}>Demote to CUSTOMER</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Add stock symbol</h3>
        <form onSubmit={handleCreateStock} className="grid-2">
          <input placeholder="Symbol" value={stockForm.symbol} onChange={(e) => setStockForm({ ...stockForm, symbol: e.target.value })} required />
          <input placeholder="Company name" value={stockForm.companyName} onChange={(e) => setStockForm({ ...stockForm, companyName: e.target.value })} required />
          <input placeholder="Sector" value={stockForm.sector} onChange={(e) => setStockForm({ ...stockForm, sector: e.target.value })} required />
          <input placeholder="Exchange" value={stockForm.exchange} onChange={(e) => setStockForm({ ...stockForm, exchange: e.target.value })} required />
          <input placeholder="Initial quote" type="number" step="0.01" value={stockForm.initialQuote} onChange={(e) => setStockForm({ ...stockForm, initialQuote: e.target.value })} required />
          <button type="submit">Add symbol</button>
        </form>
      </div>
    </div>
  );
}
