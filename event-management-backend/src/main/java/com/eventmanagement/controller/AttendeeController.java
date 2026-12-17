package com.eventmanagement.controller;

import com.eventmanagement.dto.request.AttendeeRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.service.AttendeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendees")
@RequiredArgsConstructor
public class AttendeeController {

    private final AttendeeService attendeeService;

    @PostMapping
    public ResponseEntity<AttendeeResponseDTO> addAttendee(@Valid @RequestBody AttendeeRequestDTO requestDTO) {
        AttendeeResponseDTO created = attendeeService.addAttendee(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<AttendeeResponseDTO>> getAllAttendees() {
        return ResponseEntity.ok(attendeeService.getAllAttendees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttendeeResponseDTO> getAttendeeById(@PathVariable Long id) {
        return ResponseEntity.ok(attendeeService.getAttendeeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttendeeResponseDTO> updateAttendee(
            @PathVariable Long id,
            @Valid @RequestBody AttendeeRequestDTO requestDTO) {
        return ResponseEntity.ok(attendeeService.updateAttendee(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendee(@PathVariable Long id) {
        attendeeService.deleteAttendee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<List<EventResponseDTO>> getEventsByAttendeeId(@PathVariable Long id) {
        return ResponseEntity.ok(attendeeService.getEventsByAttendeeId(id));
    }

    @GetMapping("/contact/{contact}")
    public ResponseEntity<AttendeeResponseDTO> getAttendeeByContact(@PathVariable String contact) {
        return ResponseEntity.ok(attendeeService.getAttendeeByContact(contact));
    }

    @GetMapping("/paginated")
    public ResponseEntity<PagedResponseDTO<AttendeeResponseDTO>> getAttendeesPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(attendeeService.getAttendeesPaginated(page, size, sortBy, sortDir));
    }
}