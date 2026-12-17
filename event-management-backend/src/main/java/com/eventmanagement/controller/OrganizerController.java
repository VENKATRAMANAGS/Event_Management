package com.eventmanagement.controller;

import com.eventmanagement.dto.request.OrganizerRequestDTO;
import com.eventmanagement.dto.response.OrganizerResponseDTO;
import com.eventmanagement.dto.response.PagedResponseDTO;
import com.eventmanagement.service.OrganizerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizers")
@RequiredArgsConstructor
public class OrganizerController {

    private final OrganizerService organizerService;

    @PostMapping
    public ResponseEntity<OrganizerResponseDTO> addOrganizer(@Valid @RequestBody OrganizerRequestDTO requestDTO) {
        OrganizerResponseDTO created = organizerService.addOrganizer(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<OrganizerResponseDTO>> getAllOrganizers() {
        return ResponseEntity.ok(organizerService.getAllOrganizers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizerResponseDTO> getOrganizerById(@PathVariable Long id) {
        return ResponseEntity.ok(organizerService.getOrganizerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizerResponseDTO> updateOrganizer(
            @PathVariable Long id,
            @Valid @RequestBody OrganizerRequestDTO requestDTO) {
        return ResponseEntity.ok(organizerService.updateOrganizer(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganizer(@PathVariable Long id) {
        organizerService.deleteOrganizer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paginated")
    public ResponseEntity<PagedResponseDTO<OrganizerResponseDTO>> getOrganizersPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(organizerService.getOrganizersPaginated(page, size, sortBy, sortDir));
    }
}