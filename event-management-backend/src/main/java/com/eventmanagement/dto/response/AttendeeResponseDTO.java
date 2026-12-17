package com.eventmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendeeResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String contact;
}