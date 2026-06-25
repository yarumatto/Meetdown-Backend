package com.vecchiatto.Meetup.app.backend.repository;

import com.vecchiatto.Meetup.app.backend.entity.Registration;
import com.vecchiatto.Meetup.app.backend.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, UUID> {

    Optional<Registration> findByUserIdAndEventId(UUID userId, UUID eventId);
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);
    List<Registration> findByUserIdOrderByRegisteredAtDesc(UUID userId);
    long countByEventIdAndStatus(UUID eventId, RegistrationStatus status);

    @Query("""
        SELECT r FROM Registration r
        JOIN FETCH r.user
        WHERE r.event.id = :eventId AND r.status = 'CONFIRMED'
        ORDER BY r.registeredAt ASC
        """)
    List<Registration> findConfirmedByEvent(@Param("eventId") UUID eventId);
}