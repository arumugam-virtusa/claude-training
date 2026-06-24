import React, { useEffect, useState } from "react";
import { listWatchlists, createWatchlist, deleteWatchlist } from "../api/marketscope";

export default function WatchlistsPage() {
  const [watchlists, setWatchlists] = useState([]);
  const [name, setName] = useState("");
  const [symbols, setSymbols] = useState("");
  const [error, setError] = useState(null);

  function refresh() {
    listWatchlists().then(setWatchlists).catch(() => setError("Could not load watchlists."));
  }

  useEffect(refresh, []);

  async function handleCreate(e) {
    e.preventDefault();
    setError(null);
    try {
      const symbolList = symbols.split(",").map((s) => s.trim().toUpperCase()).filter(Boolean);
      await createWatchlist(name, symbolList); // AC-04: name + at least one symbol, max 10 per customer
      setName("");
      setSymbols("");
      refresh();
    } catch (err) {
      setError(err.message || "Could not create watchlist. You may already have 10.");
    }
  }

  async function handleDelete(id) {
    await deleteWatchlist(id);
    refresh();
  }

  return (
    <div>
      <h2>Watchlists</h2>
      <div className="card">
        <h3 style={{ marginTop: 0 }}>New watchlist</h3>
        <form onSubmit={handleCreate} className="grid-2">
          <div>
            <label className="label">Name</label>
            <input value={name} onChange={(e) => setName(e.target.value)} required style={{ width: "100%" }} />
          </div>
          <div>
            <label className="label">Symbols (comma-separated)</label>
            <input value={symbols} onChange={(e) => setSymbols(e.target.value)} required style={{ width: "100%" }} />
          </div>
          <div style={{ gridColumn: "1 / -1" }}>
            <button type="submit">Create watchlist</button>
          </div>
        </form>
        {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}
      </div>

      {watchlists.map((w) => (
        <div className="card" key={w.id}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <div>
              <strong>{w.name}</strong>
              <div className="label">{w.symbols.join(", ")}</div>
            </div>
            <button className="secondary" onClick={() => handleDelete(w.id)}>Delete</button>
          </div>
        </div>
      ))}
      {watchlists.length === 0 && <p className="label">No watchlists yet — create one above.</p>}
    </div>
  );
}
