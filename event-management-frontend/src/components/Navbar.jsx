import { NavLink } from "react-router-dom";

function Navbar() {
  return (
    <nav className="navbar">
      <NavLink to="/" className="navbar-brand">
        EventHub
      </NavLink>
      <div className="nav-links">
        <NavLink to="/" end>
          Dashboard
        </NavLink>
        <NavLink to="/events">Events</NavLink>
        <NavLink to="/venues">Venues</NavLink>
        <NavLink to="/organizers">Organizers</NavLink>
        <NavLink to="/attendees">Attendees</NavLink>
      </div>
    </nav>
  );
}

export default Navbar;