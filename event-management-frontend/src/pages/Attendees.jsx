import { useEffect, useState } from "react";
import { attendeeAPI, getErrorMessage } from "../api/api";

const emptyForm = { name: "", email: "", contact: "" };

function Attendees() {
  const [attendees, setAttendees] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [searchContact, setSearchContact] = useState("");
  const [pageInfo, setPageInfo] = useState({ page: 0, totalPages: 1, last: true });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const fetchAttendees = async (page = 0) => {
    try {
      const res = await attendeeAPI.getPaginated(page, 5, "id", "asc");
      setAttendees(res.data.content);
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
    fetchAttendees(0);
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    try {
      if (editingId) {
        await attendeeAPI.update(editingId, form);
        setMessage("Attendee updated successfully.");
      } else {
        await attendeeAPI.create(form);
        setMessage("Attendee added successfully.");
      }
      setForm(emptyForm);
      setEditingId(null);
      fetchAttendees(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleSearchByContact = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    if (!searchContact.trim()) {
      fetchAttendees(0);
      return;
    }
    try {
      const res = await attendeeAPI.getByContact(searchContact.trim());
      setAttendees([res.data]);
    } catch (err) {
      setAttendees([]);
      setError(getErrorMessage(err));
    }
  };

  const handleEdit = (att) => {
    setEditingId(att.id);
    setForm({ name: att.name, email: att.email, contact: att.contact });
    setMessage("");
    setError("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this attendee?")) return;
    setError("");
    setMessage("");
    try {
      await attendeeAPI.remove(id);
      setMessage("Attendee deleted.");
      fetchAttendees(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Attendees</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>
          {editingId ? "Edit Attendee" : "Add Attendee"}
        </h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input
              placeholder="Attendee Name"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
            <input
              type="email"
              placeholder="Email"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              required
            />
            <input
              placeholder="Contact Number"
              value={form.contact}
              onChange={(e) => setForm({ ...form, contact: e.target.value })}
              required
            />
          </div>
          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId ? "Update Attendee" : "Add Attendee"}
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
        <form className="toolbar" onSubmit={handleSearchByContact}>
          <input
            style={{ maxWidth: "280px" }}
            placeholder="Find by contact number..."
            value={searchContact}
            onChange={(e) => setSearchContact(e.target.value)}
          />
          <button type="submit" className="btn btn-primary btn-sm">
            Search
          </button>
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => {
              setSearchContact("");
              fetchAttendees(0);
            }}
          >
            Reset
          </button>
        </form>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Contact</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {attendees.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: "center", color: "var(--muted)" }}>
                    No attendees found.
                  </td>
                </tr>
              ) : (
                attendees.map((a) => (
                  <tr key={a.id}>
                    <td>{a.id}</td>
                    <td>{a.name}</td>
                    <td>{a.email}</td>
                    <td>{a.contact}</td>
                    <td className="actions">
                      <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(a)}>
                        Edit
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(a.id)}>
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
            onClick={() => fetchAttendees(pageInfo.page - 1)}
          >
            Previous
          </button>
          <span>
            Page {pageInfo.page + 1} of {pageInfo.totalPages}
          </span>
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.last}
            onClick={() => fetchAttendees(pageInfo.page + 1)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}

export default Attendees;