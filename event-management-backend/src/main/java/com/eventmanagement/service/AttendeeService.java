package com.eventmanagement.service;

import com.eventmanagement.dto.request.AttendeeRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.dto.response.EventResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;

import java.util.List;

public interface AttendeeService {

    AttendeeResponseDTO addAttendee(AttendeeRequestDTO requestDTO);

    List<AttendeeResponseDTO> getAllAttendees();

    AttendeeResponseDTO getAttendeeById(Long id);

    AttendeeResponseDTO updateAttendee(Long id, AttendeeRequestDTO requestDTO);

    void deleteAttendee(Long id);

    AttendeeResponseDTO getAttendeeByContact(String contact);

    List<EventResponseDTO> getEventsByAttendeeId(Long attendeeId);

    PagedResponseDTO<AttendeeResponseDTO> getAttendeesPaginated(int page, int size, String sortBy, String sortDir);
}