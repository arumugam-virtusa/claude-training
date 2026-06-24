import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { register } from "../api/auth";

export default function RegisterPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    try {
      await register(email, password); // AC-01: new account created ACTIVE/CUSTOMER server-side
      setSuccess(true);
      setTimeout(() => navigate("/login"), 1200);
    } catch (err) {
      setError("Registration failed. Email may already be in use, or password is too short.");
    }
  }

  return (
    <div className="card" style={{ maxWidth: 380, margin: "60px auto" }}>
      <h2 style={{ marginTop: 0 }}>Create your account</h2>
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
          <label className="label">Password (min 8 characters)</label>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            minLength={8}
            required
            style={{ width: "100%", marginTop: 4 }}
          />
        </div>
        {error && <p style={{ color: "var(--color-loss)" }}>{error}</p>}
        {success && <p style={{ color: "var(--color-gain)" }}>Account created — redirecting to sign in...</p>}
        <button type="submit" style={{ width: "100%" }}>Create account</button>
      </form>
      <p style={{ marginTop: 16, fontSize: "0.85rem", color: "var(--color-text-dim)" }}>
        Already have an account? <Link to="/login">Sign in</Link>
      </p>
    </div>
  );
}
