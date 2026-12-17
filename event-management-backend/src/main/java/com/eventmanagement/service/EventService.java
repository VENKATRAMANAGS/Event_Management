package com.eventmanagement.service;

import com.eventmanagement.dto.request.EventRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;

import java.util.List;

public interface EventService {

    EventResponseDTO createEvent(EventRequestDTO requestDTO);

    List<EventResponseDTO> getAllEvents();

    EventResponseDTO getEventById(Long id);

    EventResponseDTO updateEvent(Long id, EventRequestDTO requestDTO);

    void deleteEvent(Long id);

    List<AttendeeResponseDTO> getAttendeesByEventId(Long eventId);

    List<EventResponseDTO> getEventsByOrganizerId(Long organizerId);

    List<EventResponseDTO> getEventsByVenueId(Long venueId);

    List<EventResponseDTO> getEventsByLocation(String location);

    PagedResponseDTO<EventResponseDTO> getEventsPaginated(int page, int size, String sortBy, String sortDir);

    EventResponseDTO registerAttendeeForEvent(Long eventId, Long attendeeId);

    EventResponseDTO removeAttendeeFromEvent(Long eventId, Long attendeeId);
}