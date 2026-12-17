package com.eventmanagement.mapper;

import com.eventmanagement.dto.request.OrganizerRequestDTO;
import com.eventmanagement.dto.response.OrganizerResponseDTO;
import com.eventmanagement.entity.Organizer;
import org.springframework.stereotype.Component;

@Component
public class OrganizerMapper {

    public Organizer toEntity(OrganizerRequestDTO dto) {
        Organizer organizer = new Organizer();
        organizer.setName(dto.getName().trim());
        organizer.setEmail(dto.getEmail().trim().toLowerCase());
        organizer.setOrganization(dto.getOrganization().trim());
        return organizer;
    }

    public OrganizerResponseDTO toResponseDTO(Organizer organizer) {
        return new OrganizerResponseDTO(
                organizer.getId(),
                organizer.getName(),
                organizer.getEmail(),
                organizer.getOrganization()
        );
    }
}