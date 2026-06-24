import React, { useEffect, useState } from "react";
import { getPortfolio } from "../api/marketscope";

export default function PortfolioPage() {
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    getPortfolio().then(setSummary).catch(() => setError("Could not load portfolio."));
  }, []);

  if (error) return <p style={{ color: "var(--color-loss)" }}>{error}</p>;
  if (!summary) return <p className="label">Loading...</p>;

  const isGain = Number(summary.absolutePnl) >= 0;

  return (
    <div>
      <h2>Portfolio</h2>
      <div className="grid-2" style={{ marginBottom: 16 }}>
        <div className="card">
          <div className="label">Total Invested</div>
          <div className="ticker-value">${Number(summary.totalInvested).toFixed(2)}</div>
        </div>
        <div className="card">
          <div className="label">Current Value</div>
          <div className="ticker-value">${Number(summary.currentValue).toFixed(2)}</div>
        </div>
        <div className="card">
          <div className="label">Absolute P&amp;L</div>
          <div className={`ticker-value ${isGain ? "ticker-value--gain" : "ticker-value--loss"}`}>
            {isGain ? "+" : ""}${Number(summary.absolutePnl).toFixed(2)}
          </div>
        </div>
        <div className="card">
          <div className="label">Percent P&amp;L</div>
          <div className={`ticker-value ${isGain ? "ticker-value--gain" : "ticker-value--loss"}`}>
            {isGain ? "+" : ""}{Number(summary.percentPnl).toFixed(2)}%
          </div>
        </div>
      </div>

      <div className="card">
        <table>
          <thead>
            <tr><th>Symbol</th><th>Qty</th><th>Avg Buy</th><th>Current Quote</th><th>Current Value</th></tr>
          </thead>
          <tbody>
            {summary.holdings.map((h) => (
              <tr key={h.symbol}>
                <td>{h.symbol}</td>
                <td>{h.quantity}</td>
                <td>${Number(h.averageBuyPrice).toFixed(2)}</td>
                <td>${Number(h.currentQuote).toFixed(2)}</td>
                <td>${Number(h.currentValue).toFixed(2)}</td>
              </tr>
            ))}
            {summary.holdings.length === 0 && (
              <tr><td colSpan={5} className="label">No holdings yet.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
