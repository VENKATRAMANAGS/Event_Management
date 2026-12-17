package com.eventmanagement.service.impl;

import com.eventmanagement.dto.request.AttendeeRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.entity.Attendee;
import com.eventmanagement.entity.Event;
import com.eventmanagement.exception.DuplicateResourceException;
import com.eventmanagement.exception.ResourceNotFoundException;
import com.eventmanagement.mapper.AttendeeMapper;
import com.eventmanagement.mapper.EventMapper;
import com.eventmanagement.repository.AttendeeRepository;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.service.AttendeeService;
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
public class AttendeeServiceImpl implements AttendeeService {

    private final AttendeeRepository attendeeRepository;
    private final EventRepository eventRepository;
    private final AttendeeMapper attendeeMapper;
    private final EventMapper eventMapper;

    @Override
    @Transactional
    public AttendeeResponseDTO addAttendee(AttendeeRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim().toLowerCase();
        String contact = requestDTO.getContact().trim();

        if (attendeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Attendee already exists with email: " + email);
        }
        if (attendeeRepository.existsByContact(contact)) {
            throw new DuplicateResourceException("Attendee already exists with contact: " + contact);
        }

        Attendee attendee = attendeeMapper.toEntity(requestDTO);
        Attendee savedAttendee = attendeeRepository.save(attendee);
        return attendeeMapper.toResponseDTO(savedAttendee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendeeResponseDTO> getAllAttendees() {
        return attendeeRepository.findAll()
                .stream()
                .map(attendeeMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendeeResponseDTO getAttendeeById(Long id) {
        Attendee attendee = attendeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + id));
        return attendeeMapper.toResponseDTO(attendee);
    }

    @Override
    @Transactional
    public AttendeeResponseDTO updateAttendee(Long id, AttendeeRequestDTO requestDTO) {
        Attendee attendee = attendeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + id));

        String newEmail = requestDTO.getEmail().trim().toLowerCase();
        String newContact = requestDTO.getContact().trim();

        if (!attendee.getEmail().equalsIgnoreCase(newEmail)
                && attendeeRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Another attendee already exists with email: " + newEmail);
        }
        if (!attendee.getContact().equals(newContact)
                && attendeeRepository.existsByContact(newContact)) {
            throw new DuplicateResourceException("Another attendee already exists with contact: " + newContact);
        }

        attendee.setName(requestDTO.getName().trim());
        attendee.setEmail(newEmail);
        attendee.setContact(newContact);

        Attendee updatedAttendee = attendeeRepository.save(attendee);
        return attendeeMapper.toResponseDTO(updatedAttendee);
    }

    @Override
    @Transactional
    public void deleteAttendee(Long id) {
        Attendee attendee = attendeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id: " + id));

        // Remove from owning Event side first to avoid FK constraint errors in event_attendees
        List<Event> registeredEvents = eventRepository.findByAttendeesId(id);
        for (Event event : registeredEvents) {
            event.removeAttendee(attendee);
        }

        attendeeRepository.delete(attendee);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendeeResponseDTO getAttendeeByContact(String contact) {
        Attendee attendee = attendeeRepository.findByContact(contact.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with contact: " + contact));
        return attendeeMapper.toResponseDTO(attendee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDTO> getEventsByAttendeeId(Long attendeeId) {
        if (!attendeeRepository.existsById(attendeeId)) {
            throw new ResourceNotFoundException("Attendee not found with id: " + attendeeId);
        }
        return eventRepository.findByAttendeesId(attendeeId)
                .stream()
                .map(event -> eventMapper.toResponseDTO(event, eventRepository.countAttendeesByEventId(event.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<AttendeeResponseDTO> getAttendeesPaginated(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Attendee> attendeePage = attendeeRepository.findAll(pageable);

        List<AttendeeResponseDTO> content = attendeePage.getContent()
                .stream()
                .map(attendeeMapper::toResponseDTO)
                .toList();

        return new PagedResponseDTO<>(
                content,
                attendeePage.getNumber(),
                attendeePage.getSize(),
                attendeePage.getTotalElements(),
                attendeePage.getTotalPages(),
                attendeePage.isLast()
        );
    }
}