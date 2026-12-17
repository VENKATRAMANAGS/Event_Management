import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { eventAPI, venueAPI, organizerAPI, attendeeAPI, getErrorMessage } from "../api/api";

function Dashboard() {
  const [stats, setStats] = useState({
    events: 0,
    venues: 0,
    organizers: 0,
    attendees: 0,
  });
  const [upcomingEvents, setUpcomingEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        const [evRes, vnRes, orgRes, attRes] = await Promise.all([
          eventAPI.getAll(),
          venueAPI.getAll(),
          organizerAPI.getAll(),
          attendeeAPI.getAll(),
        ]);

        setStats({
          events: evRes.data.length,
          venues: vnRes.data.length,
          organizers: orgRes.data.length,
          attendees: attRes.data.length,
        });
        setUpcomingEvents(evRes.data.slice(0, 5));
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };

    loadDashboard();
  }, []);

  if (loading) return <p>Loading dashboard...</p>;

  return (
    <div>
      <div className="page-header">
        <h1>Dashboard</h1>
        <Link to="/events" className="btn btn-primary">
          Manage Events
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-cards">
        <div className="card">
          <div className="stat-value">{stats.events}</div>
          <div className="stat-label">Total Events</div>
        </div>
        <div className="card">
          <div className="stat-value">{stats.venues}</div>
          <div className="stat-label">Venues</div>
        </div>
        <div className="card">
          <div className="stat-value">{stats.organizers}</div>
          <div className="stat-label">Organizers</div>
        </div>
        <div className="card">
          <div className="stat-value">{stats.attendees}</div>
          <div className="stat-label">Attendees</div>
        </div>
      </div>

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>Recent Events</h2>
        {upcomingEvents.length === 0 ? (
          <p style={{ color: "var(--muted)" }}>No events created yet.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Date</th>
                  <th>Venue</th>
                  <th>Seats</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {upcomingEvents.map((ev) => {
                  const full = ev.registeredAttendeesCount >= ev.venueCapacity;
                  return (
                    <tr key={ev.id}>
                      <td>{ev.title}</td>
                      <td>{new Date(ev.eventDate).toLocaleString()}</td>
                      <td>
                        {ev.venueName} ({ev.venueLocation})
                      </td>
                      <td>
                        <span className={`badge ${full ? "badge-full" : ""}`}>
                          {ev.registeredAttendeesCount} / {ev.venueCapacity}
                        </span>
                      </td>
                      <td>
                        <Link to={`/events/${ev.id}`} className="btn btn-secondary btn-sm">
                          View
                        </Link>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

export default Dashboard;