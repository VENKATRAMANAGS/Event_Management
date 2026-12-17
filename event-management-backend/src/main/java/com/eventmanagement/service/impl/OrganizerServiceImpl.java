package com.eventmanagement.service.impl;

import com.eventmanagement.dto.request.OrganizerRequestDTO;
import com.eventmanagement.dto.response.OrganizerResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.entity.Organizer;
import com.eventmanagement.exception.DuplicateResourceException;
import com.eventmanagement.exception.ResourceNotFoundException;
import com.eventmanagement.mapper.OrganizerMapper;
import com.eventmanagement.repository.OrganizerRepository;
import com.eventmanagement.service.OrganizerService;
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
public class OrganizerServiceImpl implements OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final OrganizerMapper organizerMapper;

    @Override
    @Transactional
    public OrganizerResponseDTO addOrganizer(OrganizerRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim().toLowerCase();
        if (organizerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Organizer already exists with email: " + email);
        }
        Organizer organizer = organizerMapper.toEntity(requestDTO);
        Organizer savedOrganizer = organizerRepository.save(organizer);
        return organizerMapper.toResponseDTO(savedOrganizer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizerResponseDTO> getAllOrganizers() {
        return organizerRepository.findAll()
                .stream()
                .map(organizerMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizerResponseDTO getOrganizerById(Long id) {
        Organizer organizer = organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));
        return organizerMapper.toResponseDTO(organizer);
    }

    @Override
    @Transactional
    public OrganizerResponseDTO updateOrganizer(Long id, OrganizerRequestDTO requestDTO) {
        Organizer organizer = organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));

        String newEmail = requestDTO.getEmail().trim().toLowerCase();
        if (!organizer.getEmail().equalsIgnoreCase(newEmail)
                && organizerRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Another organizer already exists with email: " + newEmail);
        }

        organizer.setName(requestDTO.getName().trim());
        organizer.setEmail(newEmail);
        organizer.setOrganization(requestDTO.getOrganization().trim());

        Organizer updatedOrganizer = organizerRepository.save(organizer);
        return organizerMapper.toResponseDTO(updatedOrganizer);
    }

    @Override
    @Transactional
    public void deleteOrganizer(Long id) {
        Organizer organizer = organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));
        organizerRepository.delete(organizer);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<OrganizerResponseDTO> getOrganizersPaginated(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Organizer> organizerPage = organizerRepository.findAll(pageable);

        List<OrganizerResponseDTO> content = organizerPage.getContent()
                .stream()
                .map(organizerMapper::toResponseDTO)
                .toList();

        return new PagedResponseDTO<>(
                content,
                organizerPage.getNumber(),
                organizerPage.getSize(),
                organizerPage.getTotalElements(),
                organizerPage.getTotalPages(),
                organizerPage.isLast()
        );
    }
}