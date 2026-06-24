import React, { useEffect, useState } from "react";
import { listStocks } from "../api/marketscope";

export default function CatalogPage() {
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    listStocks()
      .then(setStocks)
      .catch(() => setError("Could not load the stock catalog."))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <h2>Stock Catalog</h2>
      {loading && <p className="label">Loading...</p>}
      {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}
      {!loading && !error && (
        <div className="card">
          <table>
            <thead>
              <tr>
                <th>Symbol</th>
                <th>Company</th>
                <th>Sector</th>
                <th>Exchange</th>
                <th>Last Quote</th>
              </tr>
            </thead>
            <tbody>
              {stocks.map((s) => (
                <tr key={s.id}>
                  <td>{s.symbol}</td>
                  <td>{s.companyName}</td>
                  <td>{s.sector}</td>
                  <td>{s.exchange}</td>
                  <td className="ticker-value" style={{ fontSize: "1rem" }}>
                    ${Number(s.lastQuote).toFixed(2)}
                  </td>
                </tr>
              ))}
              {stocks.length === 0 && (
                <tr>
                  <td colSpan={5} className="label">No symbols found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
