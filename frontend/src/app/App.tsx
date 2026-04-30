import { Link } from "react-router-dom";
import { AppRouter } from "./router";

export default function App() {
  return (
    <div style={{ maxWidth: 960, margin: "0 auto", fontFamily: "Arial, sans-serif" }}>
      <header style={{ display: "flex", gap: 12, padding: "12px 0" }}>
        <Link to="/">Home</Link>
        <Link to="/favorites">Favorites</Link>
        <Link to="/profile">Profile</Link>
      </header>
      <AppRouter />
    </div>
  );
}
