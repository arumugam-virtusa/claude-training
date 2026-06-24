import React, { useEffect, useState } from "react";
import { listOrders, placeOrder, cancelOrder } from "../api/marketscope";

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [form, setForm] = useState({ symbol: "", side: "BUY", type: "MARKET", quantity: "", limitPrice: "" });
  const [error, setError] = useState(null);

  function refresh() {
    listOrders().then(setOrders).catch(() => setError("Could not load orders."));
  }

  useEffect(refresh, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    try {
      const payload = {
        symbol: form.symbol.toUpperCase(),
        side: form.side,
        type: form.type,
        quantity: Number(form.quantity),
        limitPrice: form.type === "LIMIT" ? Number(form.limitPrice) : null,
      };
      await placeOrder(payload); // AC-06: created PENDING server-side; AC-08: funds-checked for BUY
      setForm({ symbol: "", side: "BUY", type: "MARKET", quantity: "", limitPrice: "" });
      refresh();
    } catch (err) {
      setError(err.message || "Order rejected.");
    }
  }

  async function handleCancel(id) {
    try {
      await cancelOrder(id); // AC-07: only legal from PENDING
      refresh();
    } catch {
      setError("Could not cancel — order may no longer be PENDING.");
    }
  }

  return (
    <div>
      <h2>Orders</h2>
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Place an order</h3>
        <form onSubmit={handleSubmit} className="grid-2">
          <div>
            <label className="label">Symbol</label>
            <input value={form.symbol} onChange={(e) => setForm({ ...form, symbol: e.target.value })} required style={{ width: "100%" }} />
          </div>
          <div>
            <label className="label">Side</label>
            <select value={form.side} onChange={(e) => setForm({ ...form, side: e.target.value })} style={{ width: "100%" }}>
              <option value="BUY">BUY</option>
              <option value="SELL">SELL</option>
            </select>
          </div>
          <div>
            <label className="label">Type</label>
            <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })} style={{ width: "100%" }}>
              <option value="MARKET">MARKET</option>
              <option value="LIMIT">LIMIT</option>
            </select>
          </div>
          <div>
            <label className="label">Quantity</label>
            <input type="number" step="any" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} required style={{ width: "100%" }} />
          </div>
          {form.type === "LIMIT" && (
            <div>
              <label className="label">Limit price</label>
              <input type="number" step="0.01" value={form.limitPrice} onChange={(e) => setForm({ ...form, limitPrice: e.target.value })} required style={{ width: "100%" }} />
            </div>
          )}
          <div style={{ gridColumn: "1 / -1" }}>
            <button type="submit">Place order</button>
          </div>
        </form>
        {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}
      </div>

      <div className="card">
        <table>
          <thead>
            <tr>
              <th>Symbol</th><th>Side</th><th>Type</th><th>Qty</th><th>Status</th><th>Created</th><th></th>
            </tr>
          </thead>
          <tbody>
            {orders.map((o) => (
              <tr key={o.id}>
                <td>{o.symbol}</td>
                <td>{o.side}</td>
                <td>{o.type}</td>
                <td>{o.quantity}</td>
                <td><span className={`badge badge--${o.status.toLowerCase()}`}>{o.status}</span></td>
                <td className="label">{new Date(o.createdAt).toLocaleString()}</td>
                <td>
                  {o.status === "PENDING" && (
                    <button className="secondary" onClick={() => handleCancel(o.id)}>Cancel</button>
                  )}
                </td>
              </tr>
            ))}
            {orders.length === 0 && (
              <tr><td colSpan={7} className="label">No orders yet.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
