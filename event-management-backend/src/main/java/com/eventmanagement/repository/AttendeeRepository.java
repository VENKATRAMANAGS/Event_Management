package com.eventmanagement.repository;

import com.eventmanagement.entity.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AttendeeRepository extends JpaRepository<Attendee, Long> {

    Optional<Attendee> findByContact(String contact);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByContact(String contact);
}