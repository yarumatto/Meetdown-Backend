package com.vecchiatto.Meetup.app.backend.controller;

import com.vecchiatto.Meetup.app.backend.dto.response.RegistrationResponse;
import com.vecchiatto.Meetup.app.backend.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService regService;

    @GetMapping("/api/v1/events/{eventId}/registrations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RegistrationResponse>> getParticipants(
            @PathVariable UUID eventId, Principal p) {
        return ResponseEntity.ok(regService.getParticipants(eventId, p.getName()));
    }

    @GetMapping("/api/v1/registrations/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RegistrationResponse>> mine(Principal p) {
        return ResponseEntity.ok(regService.getMyRegistrations(p.getName()));
    }

    @GetMapping("/api/v1/events/{eventId}/registration/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Boolean>> status(
            @PathVariable UUID eventId, Principal p) {
        return ResponseEntity.ok(
                Map.of("registered", regService.isRegistered(eventId, p.getName())));
    }
}
