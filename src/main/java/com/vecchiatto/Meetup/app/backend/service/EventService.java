package com.vecchiatto.Meetup.app.backend.service;

import com.vecchiatto.Meetup.app.backend.dto.request.EventRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.EventResponse;
import com.vecchiatto.Meetup.app.backend.entity.Event;
import com.vecchiatto.Meetup.app.backend.entity.Registration;
import com.vecchiatto.Meetup.app.backend.entity.User;
import com.vecchiatto.Meetup.app.backend.enums.EventStatus;
import com.vecchiatto.Meetup.app.backend.enums.RegistrationStatus;
import com.vecchiatto.Meetup.app.backend.exception.BusinessException;
import com.vecchiatto.Meetup.app.backend.exception.ForbiddenException;
import com.vecchiatto.Meetup.app.backend.exception.ResourceNotFoundException;
import com.vecchiatto.Meetup.app.backend.mapper.EventMapper;
import com.vecchiatto.Meetup.app.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class EventService {

    private final EventRepository        eventRepo;
    private final RegistrationRepository regRepo;
    private final UserRepository         userRepo;
    private final CategoryRepository     catRepo;
    private final EventMapper            mapper;

    @Transactional(readOnly = true)
    public Page<EventResponse> getUpcoming(Pageable pageable) {
        return eventRepo.findByStatusInOrderByEventDateAsc(
                        List.of(EventStatus.OPEN, EventStatus.FULL), pageable)
                .map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> search(String keyword, Pageable pageable) {
        return eventRepo.search(keyword, LocalDateTime.now(), pageable)
                .map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EventResponse getById(UUID id) {
        return mapper.toResponse(findEvent(id));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getMyEvents(String email) {
        return mapper.toResponseList(
                eventRepo.findByOrganizerIdOrderByCreatedAtDesc(findUser(email).getId()));
    }

    public EventResponse create(EventRequest req, String email) {
        User org = findUser(email);
        Event e = Event.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .location(req.getLocation())
                .eventDate(req.getEventDate())
                .maxAttendees(req.getMaxAttendees())
                .status(EventStatus.OPEN)
                .organizer(org)
                .category(req.getCategoryId() != null
                        ? catRepo.findById(req.getCategoryId()).orElse(null) : null)
                .build();
        return mapper.toResponse(eventRepo.save(e));
    }

    public EventResponse update(UUID id, EventRequest req, String email) {
        Event e = findEvent(id);
        assertOrganizer(e, email);
        e.setTitle(req.getTitle());
        e.setDescription(req.getDescription());
        e.setLocation(req.getLocation());
        e.setEventDate(req.getEventDate());
        e.setMaxAttendees(req.getMaxAttendees());
        if (req.getCategoryId() != null)
            e.setCategory(catRepo.findById(req.getCategoryId()).orElse(null));
        return mapper.toResponse(eventRepo.save(e));
    }

    public void cancel(UUID id, String email) {
        Event e = findEvent(id);
        assertOrganizer(e, email);
        if (e.getStatus() == EventStatus.COMPLETED)
            throw new BusinessException("Impossible d'annuler un événement terminé");
        e.setStatus(EventStatus.CANCELLED);
        eventRepo.save(e);
    }

    public void delete(UUID id, String email) {
        Event e = findEvent(id);
        assertOrganizer(e, email);
        eventRepo.delete(e);
    }

    public void register(UUID eventId, String email) {
        Event e    = findEvent(eventId);
        User  user = findUser(email);
        if (e.getStatus() == EventStatus.CANCELLED)
            throw new BusinessException("Événement annulé");
        if (e.getStatus() == EventStatus.COMPLETED)
            throw new BusinessException("Événement terminé");
        if (e.getOrganizer().getEmail().equals(email))
            throw new BusinessException("L'organisateur ne peut pas s'inscrire");
        if (regRepo.existsByUserIdAndEventId(user.getId(), eventId))
            throw new BusinessException("Vous êtes déjà inscrit");
        if (e.isFull())
            throw new BusinessException("Événement complet");

        regRepo.save(Registration.builder()
                .user(user).event(e).status(RegistrationStatus.CONFIRMED).build());

        long count = regRepo.countByEventIdAndStatus(eventId, RegistrationStatus.CONFIRMED);
        if (e.getMaxAttendees() > 0 && count >= e.getMaxAttendees()) {
            e.setStatus(EventStatus.FULL);
            eventRepo.save(e);
        }
    }

    public void unregister(UUID eventId, String email) {
        User user = findUser(email);
        Registration r = regRepo.findByUserIdAndEventId(user.getId(), eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Inscription introuvable"));
        if (r.getStatus() == RegistrationStatus.CANCELLED)
            throw new BusinessException("Déjà désinscrit");
        r.setStatus(RegistrationStatus.CANCELLED);
        regRepo.save(r);
        Event e = findEvent(eventId);
        if (e.getStatus() == EventStatus.FULL) {
            e.setStatus(EventStatus.OPEN);
            eventRepo.save(e);
        }
    }

    private Event findEvent(UUID id) {
        return eventRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event introuvable : " + id));
    }

    private User findUser(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + email));
    }

    private void assertOrganizer(Event e, String email) {
        if (!e.getOrganizer().getEmail().equals(email))
            throw new ForbiddenException("Seul l'organisateur peut effectuer cette action");
    }
    @Transactional(readOnly = true)
    public Page<EventResponse> getByDateRange(
            LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return eventRepo.findByDateRange(from, to, pageable)
                .map(mapper::toResponse);
    }
}