import { BrowserRouter, Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Dashboard from "./pages/Dashboard";
import Events from "./pages/Events";
import EventDetails from "./pages/EventDetails";
import Venues from "./pages/Venues";
import Organizers from "./pages/Organizers";
import Attendees from "./pages/Attendees";

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/events" element={<Events />} />
          <Route path="/events/:id" element={<EventDetails />} />
          <Route path="/venues" element={<Venues />} />
          <Route path="/organizers" element={<Organizers />} />
          <Route path="/attendees" element={<Attendees />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App;