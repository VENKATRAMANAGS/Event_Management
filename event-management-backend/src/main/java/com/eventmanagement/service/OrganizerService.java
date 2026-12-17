package com.eventmanagement.service;

import com.eventmanagement.dto.request.OrganizerRequestDTO;
import com.eventmanagement.dto.response.OrganizerResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;

import java.util.List;

public interface OrganizerService {

    OrganizerResponseDTO addOrganizer(OrganizerRequestDTO requestDTO);

    List<OrganizerResponseDTO> getAllOrganizers();

    OrganizerResponseDTO getOrganizerById(Long id);

    OrganizerResponseDTO updateOrganizer(Long id, OrganizerRequestDTO requestDTO);

    void deleteOrganizer(Long id);

    PagedResponseDTO<OrganizerResponseDTO> getOrganizersPaginated(int page, int size, String sortBy, String sortDir);
}