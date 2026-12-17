package com.eventmanagement.repository;

import com.eventmanagement.entity.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizerRepository extends JpaRepository<Organizer, Long> {

    Optional<Organizer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}