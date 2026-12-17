package com.eventmanagement.repository;

import com.eventmanagement.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {

    List<Venue> findByLocationIgnoreCase(String location);

    boolean existsByNameIgnoreCaseAndLocationIgnoreCase(String name, String location);
}