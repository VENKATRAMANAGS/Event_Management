import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { eventAPI, venueAPI, organizerAPI, getErrorMessage } from "../api/api";

const emptyForm = {
  title: "",
  eventDate: "",
  description: "",
  venueId: "",
  organizerId: "",
};

function Events() {
  const [events, setEvents] = useState([]);
  const [venues, setVenues] = useState([]);
  const [organizers, setOrganizers] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [locationFilter, setLocationFilter] = useState("");
  const [sortDir, setSortDir] = useState("asc");
  const [pageInfo, setPageInfo] = useState({ page: 0, totalPages: 1, last: true });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const fetchEvents = async (page = 0, dir = sortDir) => {
    try {
      const res = await eventAPI.getPaginated(page, 5, "eventDate", dir);
      setEvents(res.data.content);
      setPageInfo({
        page: res.data.pageNumber,
        totalPages: res.data.totalPages || 1,
        last: res.data.last,
      });
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  useEffect(() => {
    fetchEvents(0, sortDir);
    Promise.all([venueAPI.getAll(), organizerAPI.getAll()])
      .then(([vRes, oRes]) => {
        setVenues(vRes.data);
        setOrganizers(oRes.data);
      })
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");

    const payload = {
      title: form.title,
      eventDate: form.eventDate.length === 16 ? `${form.eventDate}:00` : form.eventDate,
      description: form.description,
      venueId: Number(form.venueId),
      organizerId: Number(form.organizerId),
    };

    try {
      if (editingId) {
        await eventAPI.update(editingId, payload);
        setMessage("Event updated successfully.");
      } else {
        await eventAPI.create(payload);
        setMessage("Event created successfully.");
      }
      setForm(emptyForm);
      setEditingId(null);
      fetchEvents(pageInfo.page, sortDir);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleEdit = (ev) => {
    setEditingId(ev.id);
    setForm({
      title: ev.title,
      eventDate: ev.eventDate ? ev.eventDate.slice(0, 16) : "",
      description: ev.description || "",
      venueId: ev.venueId,
      organizerId: ev.organizerId,
    });
    setMessage("");
    setError("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this event?")) return;
    setError("");
    setMessage("");
    try {
      await eventAPI.remove(id);
      setMessage("Event deleted.");
      fetchEvents(pageInfo.page, sortDir);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleFilterLocation = async (e) => {
    e.preventDefault();
    setError("");
    if (!locationFilter.trim()) {
      fetchEvents(0, sortDir);
      return;
    }
    try {
      const res = await eventAPI.getByLocation(locationFilter.trim());
      setEvents(res.data);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const toggleSort = () => {
    const nextDir = sortDir === "asc" ? "desc" : "asc";
    setSortDir(nextDir);
    fetchEvents(0, nextDir);
  };

  return (
    <div>
      <div className="page-header">
        <h1>Events</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>{editingId ? "Edit Event" : "Create Event"}</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input
              placeholder="Event Title"
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              required
            />
            <input
              type="datetime-local"
              value={form.eventDate}
              onChange={(e) => setForm({ ...form, eventDate: e.target.value })}
              required
            />
            <select
              value={form.venueId}
              onChange={(e) => setForm({ ...form, venueId: e.target.value })}
              required
            >
              <option value="">Select Venue</option>
              {venues.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.name} — {v.location} (cap {v.capacity})
                </option>
              ))}
            </select>
            <select
              value={form.organizerId}
              onChange={(e) => setForm({ ...form, organizerId: e.target.value })}
              required
            >
              <option value="">Select Organizer</option>
              {organizers.map((o) => (
                <option key={o.id} value={o.id}>
                  {o.name} ({o.organization})
                </option>
              ))}
            </select>
          </div>
          <textarea
            rows="2"
            placeholder="Event description (optional)"
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
            style={{ marginBottom: "1rem" }}
          />
          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId ? "Update Event" : "Create Event"}
            </button>
            {editingId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setEditingId(null);
                  setForm(emptyForm);
                }}
              >
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <form className="toolbar" onSubmit={handleFilterLocation}>
          <input
            style={{ maxWidth: "240px" }}
            placeholder="Filter by location..."
            value={locationFilter}
            onChange={(e) => setLocationFilter(e.target.value)}
          />
          <button type="submit" className="btn btn-primary btn-sm">
            Filter
          </button>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => {
              setLocationFilter("");
              fetchEvents(0, sortDir);
            }}
          >
            Reset
          </button>
          <button type="button" className="btn btn-secondary btn-sm" onClick={toggleSort}>
            Date: {sortDir === "asc" ? "Oldest First ↑" : "Newest First ↓"}
          </button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Date</th>
                <th>Venue</th>
                <th>Organizer</th>
                <th>Seats</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {events.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: "center", color: "var(--muted)" }}>
                    No events found.
                  </td>
                </tr>
              ) : (
                events.map((ev) => {
                  const full = ev.registeredAttendeesCount >= ev.venueCapacity;
                  return (
                    <tr key={ev.id}>
                      <td>{ev.title}</td>
                      <td>{new Date(ev.eventDate).toLocaleString()}</td>
                      <td>
                        {ev.venueName} ({ev.venueLocation})
                      </td>
                      <td>{ev.organizerName}</td>
                      <td>
                        <span className={`badge ${full ? "badge-full" : ""}`}>
                          {ev.registeredAttendeesCount} / {ev.venueCapacity}
                        </span>
                      </td>
                      <td className="actions">
                        <Link to={`/events/${ev.id}`} className="btn btn-primary btn-sm">
                          Manage
                        </Link>
                        <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(ev)}>
                          Edit
                        </button>
                        <button className="btn btn-danger btn-sm" onClick={() => handleDelete(ev.id)}>
                          Delete
                        </button>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.page === 0}
            onClick={() => fetchEvents(pageInfo.page - 1, sortDir)}
          >
            Previous
          </button>
          <span>
            Page {pageInfo.page + 1} of {pageInfo.totalPages}
          </span>
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.last}
            onClick={() => fetchEvents(pageInfo.page + 1, sortDir)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}

export default Events;