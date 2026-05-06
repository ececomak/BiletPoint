package com.ece.eventticket.repository;

import com.ece.eventticket.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByDeletedFalse();

    @Query("""
            SELECT e
            FROM Event e
            WHERE e.deleted = false
              AND (:city IS NULL OR :city = '' OR LOWER(e.city) = LOWER(:city))
              AND (
                    :keyword IS NULL OR :keyword = ''
                    OR LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(e.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    List<Event> searchForUserAndAdmin(@Param("keyword") String keyword, @Param("city") String city);

    @Query("""
            SELECT DISTINCT e.city
            FROM Event e
            WHERE e.deleted = false AND e.city IS NOT NULL AND e.city <> ''
            ORDER BY e.city
            """)
    List<String> findDistinctCitiesByDeletedFalse();
}