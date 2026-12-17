package com.eventmanagement.service.impl;

import com.eventmanagement.dto.request.EventRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.entity.Attendee;
import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Organizer;
import com.eventmanagement.entity.Venue;
import com.eventmanagement.exception.BadRequestException;
import com.eventmanagement.exception.DuplicateResourceException;
import com.eventmanagement.exception.ResourceNotFoundException;
import com.eventmanagement.mapper.AttendeeMapper;
import com.eventmanagement.mapper.EventMapper;
import com.eventmanagement.repository.AttendeeRepository;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.OrganizerRepository;
import com.eventmanagement.repository.VenueRepository;
import com.eventmanagement.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final OrganizerRepository organizerRepository;
    private final AttendeeRepository attendeeRepository;
    private final EventMapper eventMapper;
    private final AttendeeMapper attendeeMapper;

    @Override
    @Transactional
    public EventResponseDTO createEvent(EventRequestDTO requestDTO) {
        Venue venue = venueRepository.findById(requestDTO.getVenueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + requestDTO.getVenueId()));
        Organizer organizer = organizerRepository.findById(requestDTO.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + requestDTO.getOrganizerId()));

        Event event = eventMapper.toEntity(requestDTO, venue, organizer);
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toResponseDTO(savedEvent, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponseDTO getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        long count = eventRepository.countAttendeesByEventId(id);
        return eventMapper.toResponseDTO(event, count);
    }

    @Override
    @Transactional
    public EventResponseDTO updateEvent(Long id, EventRequestDTO requestDTO) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        Venue newVenue = venueRepository.findById(requestDTO.getVenueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + requestDTO.getVenueId()));
        Organizer newOrganizer = organizerRepository.findById(requestDTO.getOrganizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + requestDTO.getOrganizerId()));

        long registeredCount = eventRepository.countAttendeesByEventId(id);
        if (newVenue.getCapacity() < registeredCount) {
            throw new BadRequestException(
                    "Cannot move event to venue '" + newVenue.getName() + "' (capacity "
                            + newVenue.getCapacity() + ") because " + registeredCount
                            + " attendees are already registered.");
        }

        event.setTitle(requestDTO.getTitle().trim());
        event.setEventDate(requestDTO.getEventDate());
        event.setDescription(requestDTO.getDescription() != null ? requestDTO.getDescription().trim() : null);
        event.setVenue(newVenue);
        event.setOrganizer(newOrganizer);

        Event updatedEvent = eventRepository.save(event);
        return eventMapper.toResponseDTO(updatedEvent, registeredCount);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        eventRepository.delete(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendeeResponseDTO> getAttendeesByEventId(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        return event.getAttendees()
                .stream()
                .map(attendeeMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getEventsByOrganizerId(Long organizerId) {
        if (!organizerRepository.existsById(organizerId)) {
            throw new ResourceNotFoundException("Organizer not found with id: " + organizerId);
        }
        return eventRepository.findByOrganizerId(organizerId)
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getEventsByVenueId(Long venueId) {
        if (!venueRepository.existsById(venueId)) {
            throw new ResourceNotFoundException("Venue not found with id: " + venueId);
        }
        return eventRepository.findByVenueId(venueId)
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getEventsByLocation(String location) {
        return eventRepository.findEventsByLocation(location.trim())
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<EventResponseDTO> getEventsPaginated(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Event> eventPage = eventRepository.findAll(pageable);

        List<EventResponseDTO> content = eventPage.getContent()
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();

        return new PagedResponseDTO<>(
                content,
                eventPage.getNumber(),
                eventPage.getSize(),
                eventPage.getTotalElements(),
                eventPage.getTotalPages(),
                eventPage.isLast()
        );
    }

    @Override
    @Transactional
    public EventResponseDTO registerAttendeeForEvent(Long eventId, Long attendeeId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Attendee attendee = attendeeRepository.findById(attendeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + attendeeId));

        // 1. Prevent duplicate registration
        if (event.getAttendees().contains(attendee)) {
            throw new DuplicateResourceException(
                    "Attendee '" + attendee.getName() + "' is already registered for event '" + event.getTitle() + "'");
        }

        // 2. Check venue capacity before registering
        long currentCount = eventRepository.countAttendeesByEventId(eventId);
        int capacity = event.getVenue().getCapacity();
        if (currentCount >= capacity) {
            throw new BadRequestException(
                    "Event '" + event.getTitle() + "' is already at full capacity (" + capacity + "/" + capacity + ")");
        }

        event.addAttendee(attendee);
        eventRepository.save(event);

        return eventMapper.toResponseDTO(event, currentCount + 1);
    }

    @Override
    @Transactional
    public EventResponseDTO removeAttendeeFromEvent(Long eventId, Long attendeeId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Attendee attendee = attendeeRepository.findById(attendeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + attendeeId));

        if (!event.getAttendees().contains(attendee)) {
            throw new BadRequestException(
                    "Attendee '" + attendee.getName() + "' is not registered for event '" + event.getTitle() + "'");
        }

        event.removeAttendee(attendee);
        eventRepository.save(event);

        long updatedCount = eventRepository.countAttendeesByEventId(eventId);
        return eventMapper.toResponseDTO(event, updatedCount);
    }
}