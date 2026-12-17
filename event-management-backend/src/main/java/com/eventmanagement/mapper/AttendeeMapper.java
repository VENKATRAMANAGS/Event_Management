package com.eventmanagement.mapper;

import com.eventmanagement.dto.request.AttendeeRequestDTO;
import com.eventmanagement.dto.response.AttendeeResponseDTO;
import com.eventmanagement.entity.Attendee;
import org.springframework.stereotype.Component;

@Component
public class AttendeeMapper {

    public Attendee toEntity(AttendeeRequestDTO dto) {
        Attendee attendee = new Attendee();
        attendee.setName(dto.getName().trim());
        attendee.setEmail(dto.getEmail().trim().toLowerCase());
        attendee.setContact(dto.getContact().trim());
        return attendee;
    }

    public AttendeeResponseDTO toResponseDTO(Attendee attendee) {
        return new AttendeeResponseDTO(
                attendee.getId(),
                attendee.getName(),
                attendee.getEmail(),
                attendee.getContact()
        );
    }
}