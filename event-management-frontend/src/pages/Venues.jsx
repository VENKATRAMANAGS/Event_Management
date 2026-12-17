import { useEffect, useState } from "react";
import { venueAPI, getErrorMessage } from "../api/api";

const emptyForm = { name: "", location: "", capacity: "" };

function Venues() {
  const [venues, setVenues] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [pageInfo, setPageInfo] = useState({ page: 0, totalPages: 1, last: true });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const fetchVenues = async (page = 0) => {
    try {
      const res = await venueAPI.getPaginated(page, 5, "id", "asc");
      setVenues(res.data.content);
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
    fetchVenues(0);
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    const payload = { ...form, capacity: Number(form.capacity) };

    try {
      if (editingId) {
        await venueAPI.update(editingId, payload);
        setMessage("Venue updated successfully.");
      } else {
        await venueAPI.create(payload);
        setMessage("Venue added successfully.");
      }
      setForm(emptyForm);
      setEditingId(null);
      fetchVenues(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleEdit = (venue) => {
    setEditingId(venue.id);
    setForm({ name: venue.name, location: venue.location, capacity: venue.capacity });
    setMessage("");
    setError("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this venue and its events?")) return;
    setError("");
    setMessage("");
    try {
      await venueAPI.remove(id);
      setMessage("Venue deleted.");
      fetchVenues(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Venues</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>{editingId ? "Edit Venue" : "Add Venue"}</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input
              placeholder="Venue Name"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
            <input
              placeholder="Location (e.g., Chennai)"
              value={form.location}
              onChange={(e) => setForm({ ...form, location: e.target.value })}
              required
            />
            <input
              type="number"
              min="1"
              placeholder="Capacity"
              value={form.capacity}
              onChange={(e) => setForm({ ...form, capacity: e.target.value })}
              required
            />
          </div>
          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId ? "Update Venue" : "Add Venue"}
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
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Location</th>
                <th>Capacity</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {venues.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: "center", color: "var(--muted)" }}>
                    No venues found.
                  </td>
                </tr>
              ) : (
                venues.map((v) => (
                  <tr key={v.id}>
                    <td>{v.id}</td>
                    <td>{v.name}</td>
                    <td>{v.location}</td>
                    <td>{v.capacity}</td>
                    <td className="actions">
                      <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(v)}>
                        Edit
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(v.id)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination">
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.page === 0}
            onClick={() => fetchVenues(pageInfo.page - 1)}
          >
            Previous
          </button>
          <span>
            Page {pageInfo.page + 1} of {pageInfo.totalPages}
          </span>
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.last}
            onClick={() => fetchVenues(pageInfo.page + 1)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}

export default Venues;