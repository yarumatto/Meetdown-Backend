package com.vecchiatto.Meetup.app.backend.service;

import com.vecchiatto.Meetup.app.backend.dto.response.RegistrationResponse;
import com.vecchiatto.Meetup.app.backend.entity.Registration;
import com.vecchiatto.Meetup.app.backend.exception.ForbiddenException;
import com.vecchiatto.Meetup.app.backend.exception.ResourceNotFoundException;
import com.vecchiatto.Meetup.app.backend.repository.EventRepository;
import com.vecchiatto.Meetup.app.backend.repository.RegistrationRepository;
import com.vecchiatto.Meetup.app.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistrationService {

    private final RegistrationRepository regRepo;
    private final UserRepository         userRepo;
    private final EventRepository        eventRepo;

    public List<RegistrationResponse> getParticipants(UUID eventId, String callerEmail) {
        var event = eventRepo.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event introuvable"));
        if (!event.getOrganizer().getEmail().equals(callerEmail))
            throw new ForbiddenException("Seul l'organisateur peut voir la liste");
        return regRepo.findConfirmedByEvent(eventId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<RegistrationResponse> getMyRegistrations(String email) {
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable"));
        return regRepo.findByUserIdOrderByRegisteredAtDesc(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public boolean isRegistered(UUID eventId, String email) {
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable"));
        return regRepo.existsByUserIdAndEventId(user.getId(), eventId);
    }

    private RegistrationResponse toDto(Registration r) {
        return RegistrationResponse.builder()
                .id(r.getId())
                .eventId(r.getEvent().getId())
                .eventTitle(r.getEvent().getTitle())
                .eventDate(r.getEvent().getEventDate())
                .userId(r.getUser().getId())
                .username(r.getUser().getUsername())
                .status(r.getStatus())
                .registeredAt(r.getRegisteredAt())
                .build();
    }
}