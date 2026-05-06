package com.ece.eventticket.repository;

import com.ece.eventticket.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByDeletedFalse();

    List<Event> findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndVenueContainingIgnoreCaseOrDeletedFalseAndCategoryContainingIgnoreCase(
            String name,
            String venue,
            String category
    );
}