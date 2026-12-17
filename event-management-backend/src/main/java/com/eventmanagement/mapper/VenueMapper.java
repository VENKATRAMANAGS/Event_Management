package com.eventmanagement.mapper;

import com.eventmanagement.dto.request.VenueRequestDTO;
import com.eventmanagement.dto.response.VenueResponseDTO;
import com.eventmanagement.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class VenueMapper {

    public Venue toEntity(VenueRequestDTO dto) {
        Venue venue = new Venue();
        venue.setName(dto.getName().trim());
        venue.setLocation(dto.getLocation().trim());
        venue.setCapacity(dto.getCapacity());
        return venue;
    }

    public VenueResponseDTO toResponseDTO(Venue venue) {
        return new VenueResponseDTO(
                venue.getId(),
                venue.getName(),
                venue.getLocation(),
                venue.getCapacity()
        );
    }
}