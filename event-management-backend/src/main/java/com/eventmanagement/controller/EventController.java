package com.eventmanagement.controller;

import com.eventmanagement.dto.request.EventRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventResponseDTO> createEvent(@Valid @RequestBody EventRequestDTO requestDTO) {
        EventResponseDTO created = eventService.createEvent(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDTO> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDTO> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDTO requestDTO) {
        return ResponseEntity.ok(eventService.updateEvent(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{eventId}/attendees")
    public ResponseEntity<List<AttendeeResponseDTO>> getAttendeesByEventId(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getAttendeesByEventId(eventId));
    }

    @GetMapping("/organizer/{organizerId}")
    public ResponseEntity<List<EventResponseDTO>> getEventsByOrganizerId(@PathVariable Long organizerId) {
        return ResponseEntity.ok(eventService.getEventsByOrganizerId(organizerId));
    }

    @GetMapping("/venue/{venueId}")
    public ResponseEntity<List<EventResponseDTO>> getEventsByVenueId(@PathVariable Long venueId) {
        return ResponseEntity.ok(eventService.getEventsByVenueId(venueId));
    }

    @GetMapping("/location")
    public ResponseEntity<List<EventResponseDTO>> getEventsByLocation(@RequestParam String location) {
        return ResponseEntity.ok(eventService.getEventsByLocation(location));
    }

    @GetMapping("/paginated")
    public ResponseEntity<PagedResponseDTO<EventResponseDTO>> getEventsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "eventDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(eventService.getEventsPaginated(page, size, sortBy, sortDir));
    }

    @PostMapping("/{eventId}/attendees/{attendeeId}")
    public ResponseEntity<EventResponseDTO> registerAttendee(
            @PathVariable Long eventId,
            @PathVariable Long attendeeId) {
        return ResponseEntity.ok(eventService.registerAttendeeForEvent(eventId, attendeeId));
    }

    @DeleteMapping("/{eventId}/attendees/{attendeeId}")
    public ResponseEntity<EventResponseDTO> removeAttendee(
            @PathVariable Long eventId,
            @PathVariable Long attendeeId) {
        return ResponseEntity.ok(eventService.removeAttendeeFromEvent(eventId, attendeeId));
    }
}