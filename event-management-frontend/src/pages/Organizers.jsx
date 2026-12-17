import { useEffect, useState } from "react";
import { organizerAPI, getErrorMessage } from "../api/api";

const emptyForm = { name: "", email: "", organization: "" };

function Organizers() {
  const [organizers, setOrganizers] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [pageInfo, setPageInfo] = useState({ page: 0, totalPages: 1, last: true });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const fetchOrganizers = async (page = 0) => {
    try {
      const res = await organizerAPI.getPaginated(page, 5, "id", "asc");
      setOrganizers(res.data.content);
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
    fetchOrganizers(0);
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    try {
      if (editingId) {
        await organizerAPI.update(editingId, form);
        setMessage("Organizer updated successfully.");
      } else {
        await organizerAPI.create(form);
        setMessage("Organizer added successfully.");
      }
      setForm(emptyForm);
      setEditingId(null);
      fetchOrganizers(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const handleEdit = (org) => {
    setEditingId(org.id);
    setForm({ name: org.name, email: org.email, organization: org.organization });
    setMessage("");
    setError("");
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this organizer and their events?")) return;
    setError("");
    setMessage("");
    try {
      await organizerAPI.remove(id);
      setMessage("Organizer deleted.");
      fetchOrganizers(pageInfo.page);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1>Organizers</h1>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card">
        <h2 style={{ marginBottom: "1rem" }}>
          {editingId ? "Edit Organizer" : "Add Organizer"}
        </h2>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <input
              placeholder="Organizer Name"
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
              placeholder="Organization"
              value={form.organization}
              onChange={(e) => setForm({ ...form, organization: e.target.value })}
              required
            />
          </div>
          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId ? "Update Organizer" : "Add Organizer"}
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
                <th>Email</th>
                <th>Organization</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {organizers.length === 0 ? (
                <tr>
                  <td colSpan="5" style={{ textAlign: "center", color: "var(--muted)" }}>
                    No organizers found.
                  </td>
                </tr>
              ) : (
                organizers.map((o) => (
                  <tr key={o.id}>
                    <td>{o.id}</td>
                    <td>{o.name}</td>
                    <td>{o.email}</td>
                    <td>{o.organization}</td>
                    <td className="actions">
                      <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(o)}>
                        Edit
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(o.id)}>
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
            onClick={() => fetchOrganizers(pageInfo.page - 1)}
          >
            Previous
          </button>
          <span>
            Page {pageInfo.page + 1} of {pageInfo.totalPages}
          </span>
          <button
            className="btn btn-secondary btn-sm"
            disabled={pageInfo.last}
            onClick={() => fetchOrganizers(pageInfo.page + 1)}
          >
            Next
          </button>
        </div>
      </div>
    </div>
  );
}

export default Organizers;