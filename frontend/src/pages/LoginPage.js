import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { login } from "../api/auth";
import { getMe } from "../api/auth";
import { useAuth } from "../hooks/useAuth";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(null);
  const { setUser } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    try {
      await login(email, password);
      const me = await getMe();
      setUser(me);
      navigate("/portfolio");
    } catch (err) {
      setError("Could not sign in. Check your email and password.");
    }
  }

  return (
    <div className="card" style={{ maxWidth: 380, margin: "60px auto" }}>
      <h2 style={{ marginTop: 0 }}>Sign in</h2>
      <form onSubmit={handleSubmit}>
        <div style={{ marginBottom: 12 }}>
          <label className="label">Email</label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            style={{ width: "100%", marginTop: 4 }}
          />
        </div>
        <div style={{ marginBottom: 16 }}>
          <label className="label">Password</label>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            style={{ width: "100%", marginTop: 4 }}
          />
        </div>
        {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}
        <button type="submit" style={{ width: "100%" }}>Sign in</button>
      </form>
      <p style={{ marginTop: 16, fontSize: "0.85rem", color: "var(--color-text-dim)" }}>
        No account? <Link to="/register">Register</Link>
      </p>
    </div>
  );
}
