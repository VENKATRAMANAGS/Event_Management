package com.eventmanagement.service.impl;

import com.eventmanagement.dto.request.VenueRequestDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.dto.response.VenueResponseDTO;
import com.eventmanagement.entity.Venue;
import com.eventmanagement.exception.DuplicateResourceException;
import com.eventmanagement.exception.ResourceNotFoundException;
import com.eventmanagement.mapper.VenueMapper;
import com.eventmanagement.repository.VenueRepository;
import com.eventmanagement.service.VenueService;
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
public class VenueServiceImpl implements VenueService {

    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    @Override
    @Transactional
    public VenueResponseDTO addVenue(VenueRequestDTO requestDTO) {
        if (venueRepository.existsByNameIgnoreCaseAndLocationIgnoreCase(
                requestDTO.getName().trim(), requestDTO.getLocation().trim())) {
            throw new DuplicateResourceException(
                    "Venue already exists with name '" + requestDTO.getName() + "' at '" + requestDTO.getLocation() + "'");
        }
        Venue venue = venueMapper.toEntity(requestDTO);
        Venue savedVenue = venueRepository.save(venue);
        return venueMapper.toResponseDTO(savedVenue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VenueResponseDTO> getAllVenues() {
        return venueRepository.findAll()
                .stream()
                .map(venueMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VenueResponseDTO getVenueById(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
        return venueMapper.toResponseDTO(venue);
    }

    @Override
    @Transactional
    public VenueResponseDTO updateVenue(Long id, VenueRequestDTO requestDTO) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));

        venue.setName(requestDTO.getName().trim());
        venue.setLocation(requestDTO.getLocation().trim());
        venue.setCapacity(requestDTO.getCapacity());

        Venue updatedVenue = venueRepository.save(venue);
        return venueMapper.toResponseDTO(updatedVenue);
    }

    @Override
    @Transactional
    public void deleteVenue(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
        venueRepository.delete(venue);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<VenueResponseDTO> getVenuesPaginated(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Venue> venuePage = venueRepository.findAll(pageable);

        List<VenueResponseDTO> content = venuePage.getContent()
                .stream()
                .map(venueMapper::toResponseDTO)
                .toList();

        return new PagedResponseDTO<>(
                content,
                venuePage.getNumber(),
                venuePage.getSize(),
                venuePage.getTotalElements(),
                venuePage.getTotalPages(),
                venuePage.isLast()
        );
    }
}