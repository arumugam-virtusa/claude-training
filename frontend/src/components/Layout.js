import React from "react";
import { Link, useLocation } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const location = useLocation();

  const isActive = (path) => location.pathname === path;

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__brand">MARKETSCOPE</div>
        {user && (
          <nav className="app-nav">
            <Link to="/catalog" className={isActive("/catalog") ? "active" : ""}>Catalog</Link>
            <Link to="/watchlists" className={isActive("/watchlists") ? "active" : ""}>Watchlists</Link>
            <Link to="/orders" className={isActive("/orders") ? "active" : ""}>Orders</Link>
            <Link to="/portfolio" className={isActive("/portfolio") ? "active" : ""}>Portfolio</Link>
            <Link to="/analytics" className={isActive("/analytics") ? "active" : ""}>Analytics</Link>
            {user.role === "ADMIN" && (
              <Link to="/admin" className={isActive("/admin") ? "active" : ""}>Admin</Link>
            )}
            <button className="secondary" onClick={logout}>Log out</button>
          </nav>
        )}
      </header>
      <main className="app-main">{children}</main>
    </div>
  );
}
