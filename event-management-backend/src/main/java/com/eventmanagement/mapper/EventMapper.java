package com.eventmanagement.mapper;

import com.eventmanagement.dto.request.EventRequestDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Organizer;
import com.eventmanagement.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public Event toEntity(EventRequestDTO dto, Venue venue, Organizer organizer) {
        Event event = new Event();
        event.setTitle(dto.getTitle().trim());
        event.setEventDate(dto.getEventDate());
        event.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        event.setVenue(venue);
        event.setOrganizer(organizer);
        return event;
    }

    public EventResponseDTO toResponseDTO(Event event, long attendeeCount) {
        return new EventResponseDTO(
                event.getId(),
                event.getTitle(),
                event.getEventDate(),
                event.getDescription(),
                event.getVenue().getId(),
                event.getVenue().getName(),
                event.getVenue().getLocation(),
                event.getVenue().getCapacity(),
                event.getOrganizer().getId(),
                event.getOrganizer().getName(),
                event.getOrganizer().getOrganization(),
                attendeeCount
        );
    }
}