import React, { useEffect, useState } from "react";
import { getDailyStats } from "../api/marketscope";

function ChangeTable({ title, rows }) {
  return (
    <div className="card">
      <h3 style={{ marginTop: 0 }}>{title}</h3>
      <table>
        <thead>
          <tr><th>Symbol</th><th>Daily Change</th><th>Quote</th></tr>
        </thead>
        <tbody>
          {rows.map((r) => {
            const isGain = Number(r.dailyPercentChange) >= 0;
            return (
              <tr key={r.symbol}>
                <td>{r.symbol}</td>
                <td className={isGain ? "ticker-value--gain" : "ticker-value--loss"} style={{ fontFamily: "var(--font-data)" }}>
                  {isGain ? "+" : ""}{Number(r.dailyPercentChange).toFixed(2)}%
                </td>
                <td>${Number(r.currentQuote).toFixed(2)}</td>
              </tr>
            );
          })}
          {rows.length === 0 && <tr><td colSpan={3} className="label">No holdings to rank yet.</td></tr>}
        </tbody>
      </table>
    </div>
  );
}

export default function AnalyticsPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    getDailyStats().then(setStats).catch(() => setError("Could not load daily stats."));
  }, []);

  if (error) return <p style={{ color: "var(--color-loss)" }}>{error}</p>;
  if (!stats) return <p className="label">Loading...</p>;

  return (
    <div>
      <h2>Daily Analytics</h2>
      <div className="grid-2">
        <ChangeTable title="Top Gainers" rows={stats.gainers} />
        <ChangeTable title="Top Losers" rows={stats.losers} />
      </div>
    </div>
  );
}
