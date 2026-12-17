import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { eventAPI, attendeeAPI, getErrorMessage } from "../api/api";

function EventDetails() {
  const { id } = useParams();
  const [event, setEvent] = useState(null);
  const [registered, setRegistered] = useState([]);
  const [allAttendees, setAllAttendees] = useState([]);
  const [selectedAttendeeId, setSelectedAttendeeId] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const loadDetails = async () => {
    try {
      const [evRes, regRes, allRes] = await Promise.all([
        eventAPI.getById(id),
        eventAPI.getAttendees(id),
        attendeeAPI.getAll(),
      ]);
      setEvent(evRes.data);
      setRegistered(regRes.data);
      setAllAttendees(allRes.data);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDetails();
  }, [id]);

  const handleRegister = async (e) => {
    e.preventDefault();
    if (!selectedAttendeeId) return;
    setError("");
    setMessage("");
    try {
      await eventAPI.registerAttendee(id, selectedAttendeeId);
      setMessage("Attendee registered successfully!");
      setSelectedAttendeeId("");
      loadDetails();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleRemove = async (attendeeId) => {
    setError("");
    setMessage("");
    try {
      await eventAPI.removeAttendee(id, attendeeId);
      setMessage("Attendee removed from event.");
      loadDetails();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  if (loading) return <p>Loading event details...</p>;
  if (!event) return <div className="alert alert-error">{error || "Event not found."}</div>;

  const isFull = event.registeredAttendeesCount >= event.venueCapacity;

  return (
    <div>
      <div className="page-header">
        <h1>{event.title}</h1>
        <Link to="/events" className="btn btn-secondary">
          Back to Events
        </Link>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <p>
          <strong>Date:</strong> {new Date(event.eventDate).toLocaleString()}
        </p>
        <p>
          <strong>Venue:</strong> {event.venueName} — {event.venueLocation}
        </p>
        <p>
          <strong>Organizer:</strong> {event.organizerName} ({event.organizerOrganization})
        </p>
        <p>
          <strong>Seats:</strong>{" "}
          <span className={`badge ${isFull ? "badge-full" : ""}`}>
            {event.registeredAttendeesCount} / {event.venueCapacity}{" "}
            {isFull ? "(FULL)" : "(Available)"}
          </span>
        </p>
        {event.description && (
          <p style={{ marginTop: "0.75rem", color: "var(--muted)" }}>{event.description}</p>
        )}
      </div>

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>Register Attendee</h2>
        <form className="toolbar" onSubmit={handleRegister}>
          <select
            style={{ maxWidth: "320px" }}
            value={selectedAttendeeId}
            onChange={(e) => setSelectedAttendeeId(e.target.value)}
            required
          >
            <option value="">Select Attendee</option>
            {allAttendees.map((a) => (
              <option key={a.id} value={a.id}>
                {a.name} ({a.email})
              </option>
            ))}
          </select>
          <button type="submit" className="btn btn-primary">
            Register
          </button>
        </form>
      </div>

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>Registered Attendees ({registered.length})</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Contact</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {registered.length === 0 ? (
                <tr>
                  <td colSpan="4" style={{ textAlign: "center", color: "var(--muted)" }}>
                    No attendees registered yet.
                  </td>
                </tr>
              ) : (
                registered.map((a) => (
                  <tr key={a.id}>
                    <td>{a.name}</td>
                    <td>{a.email}</td>
                    <td>{a.contact}</td>
                    <td>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => handleRemove(a.id)}
                      >
                        Remove
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export default EventDetails;