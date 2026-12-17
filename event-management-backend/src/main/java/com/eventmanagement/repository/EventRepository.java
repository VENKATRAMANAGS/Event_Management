package com.eventmanagement.repository;

import com.eventmanagement.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Derived query methods (Spring parses the method name automatically)
    List<Event> findByOrganizerId(Long organizerId);

    List<Event> findByVenueId(Long venueId);

    List<Event> findByAttendeesId(Long attendeeId);

    // JPQL query (uses Java Entity & field names, NOT DB table/column names)
    @Query("SELECT e FROM Event e WHERE LOWER(e.venue.location) = LOWER(:location)")
    List<Event> findEventsByLocation(@Param("location") String location);

    // Native SQL query (uses actual PostgreSQL table & column names)
    @Query(value = "SELECT COUNT(*) FROM event_attendees WHERE event_id = :eventId", nativeQuery = true)
    long countAttendeesByEventId(@Param("eventId") Long eventId);
}