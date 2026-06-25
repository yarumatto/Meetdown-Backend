package com.vecchiatto.Meetup.app.backend.repository;

import com.vecchiatto.Meetup.app.backend.entity.Event;
import com.vecchiatto.Meetup.app.backend.enums.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

    Page<Event> findByStatusInOrderByEventDateAsc(
            List<EventStatus> statuses, Pageable pageable);

    List<Event> findByOrganizerIdOrderByCreatedAtDesc(UUID organizerId);

    @Query("""
        SELECT e FROM Event e
        WHERE e.status IN ('OPEN','FULL')
          AND e.eventDate > :now
          AND (LOWER(e.title)    LIKE LOWER(CONCAT('%',:k,'%'))
           OR  LOWER(e.location) LIKE LOWER(CONCAT('%',:k,'%')))
        ORDER BY e.eventDate ASC
        """)
    Page<Event> search(@Param("k") String keyword,
                       @Param("now") LocalDateTime now,
                       Pageable pageable);
    @Query("""
    SELECT e FROM Event e
    WHERE e.status IN ('OPEN','FULL')
      AND e.eventDate >= :from
      AND e.eventDate <= :to
    ORDER BY e.eventDate ASC
    """)
    Page<Event> findByDateRange(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);
}