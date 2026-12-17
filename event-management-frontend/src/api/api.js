import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
  headers: {
    "Content-Type": "application/json",
  },
});

// Helper to extract readable error messages from Spring Boot ErrorResponse
export const getErrorMessage = (error) => {
  const data = error.response?.data;
  if (data?.validationErrors) {
    return Object.values(data.validationErrors).join(" | ");
  }
  return data?.message || error.message || "Something went wrong";
};

// Venue APIs
export const venueAPI = {
  getAll: () => api.get("/venues"),
  getById: (id) => api.get(`/venues/${id}`),
  create: (data) => api.post("/venues", data),
  update: (id, data) => api.put(`/venues/${id}`, data),
  remove: (id) => api.delete(`/venues/${id}`),
  getEvents: (id) => api.get(`/venues/${id}/events`),
  getPaginated: (page = 0, size = 5, sortBy = "id", sortDir = "asc") =>
    api.get(`/venues/paginated?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`),
};

// Organizer APIs
export const organizerAPI = {
  getAll: () => api.get("/organizers"),
  getById: (id) => api.get(`/organizers/${id}`),
  create: (data) => api.post("/organizers", data),
  update: (id, data) => api.put(`/organizers/${id}`, data),
  remove: (id) => api.delete(`/organizers/${id}`),
  getPaginated: (page = 0, size = 5, sortBy = "id", sortDir = "asc") =>
    api.get(`/organizers/paginated?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`),
};

// Attendee APIs
export const attendeeAPI = {
  getAll: () => api.get("/attendees"),
  getById: (id) => api.get(`/attendees/${id}`),
  getByContact: (contact) => api.get(`/attendees/contact/${contact}`),
  create: (data) => api.post("/attendees", data),
  update: (id, data) => api.put(`/attendees/${id}`, data),
  remove: (id) => api.delete(`/attendees/${id}`),
  getEvents: (id) => api.get(`/attendees/${id}/events`),
  getPaginated: (page = 0, size = 5, sortBy = "id", sortDir = "asc") =>
    api.get(`/attendees/paginated?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`),
};

// Event APIs
export const eventAPI = {
  getAll: () => api.get("/events"),
  getById: (id) => api.get(`/events/${id}`),
  create: (data) => api.post("/events", data),
  update: (id, data) => api.put(`/events/${id}`, data),
  remove: (id) => api.delete(`/events/${id}`),
  getAttendees: (id) => api.get(`/events/${id}/attendees`),
  getByLocation: (location) => api.get(`/events/location?location=${encodeURIComponent(location)}`),
  getByVenue: (venueId) => api.get(`/events/venue/${venueId}`),
  getByOrganizer: (organizerId) => api.get(`/events/organizer/${organizerId}`),
  registerAttendee: (eventId, attendeeId) =>
    api.post(`/events/${eventId}/attendees/${attendeeId}`),
  removeAttendee: (eventId, attendeeId) =>
    api.delete(`/events/${eventId}/attendees/${attendeeId}`),
  getPaginated: (page = 0, size = 5, sortBy = "eventDate", sortDir = "asc") =>
    api.get(`/events/paginated?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`),
};

export default api;