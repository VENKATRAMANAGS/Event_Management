package com.eventmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventResponseDTO {

    private Long id;
    private String title;
    private LocalDateTime eventDate;
    private String description;

    // Flat summary fields (NO bidirectional entity loops!)
    private Long venueId;
    private String venueName;
    private String venueLocation;
    private Integer venueCapacity;

    private Long organizerId;
    private String organizerName;
    private String organizerOrganization;

    private long registeredAttendeesCount;
}