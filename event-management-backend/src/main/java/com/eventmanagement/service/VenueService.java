package com.eventmanagement.service;

import com.eventmanagement.dto.request.VenueRequestDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.dto.response.VenueResponseDTO;

import java.util.List;

public interface VenueService {

    VenueResponseDTO addVenue(VenueRequestDTO requestDTO);

    List<VenueResponseDTO> getAllVenues();

    VenueResponseDTO getVenueById(Long id);

    VenueResponseDTO updateVenue(Long id, VenueRequestDTO requestDTO);

    void deleteVenue(Long id);

    PagedResponseDTO<VenueResponseDTO> getVenuesPaginated(int page, int size, String sortBy, String sortDir);
}