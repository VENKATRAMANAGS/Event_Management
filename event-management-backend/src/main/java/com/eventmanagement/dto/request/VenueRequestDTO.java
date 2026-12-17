package com.eventmanagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VenueRequestDTO {

    @NotBlank(message = "Venue name is required")
    @Size(min = 2, max = 150, message = "Venue name must be between 2 and 150 characters")
    private String name;

    @NotBlank(message = "Venue location is required")
    @Size(min = 2, max = 200, message = "Location must be between 2 and 200 characters")
    private String location;

    @NotNull(message = "Venue capacity is required")
    @Min(value = 1, message = "Venue capacity must be at least 1")
    @Max(value = 100000, message = "Venue capacity cannot exceed 100,000")
    private Integer capacity;
}