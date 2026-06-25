package com.vecchiatto.Meetup.app.backend.controller;

import com.vecchiatto.Meetup.app.backend.dto.request.EventRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.EventResponse;
import com.vecchiatto.Meetup.app.backend.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<Page<EventResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @PageableDefault(size = 12, sort = "eventDate") Pageable pageable) {

        if (search != null && !search.isBlank())
            return ResponseEntity.ok(eventService.search(search, pageable));

        if (from != null && to != null) {
            LocalDateTime fromDate = LocalDateTime.parse(from);
            LocalDateTime toDate   = LocalDateTime.parse(to);
            return ResponseEntity.ok(eventService.getByDateRange(fromDate, toDate, pageable));
        }

        return ResponseEntity.ok(eventService.getUpcoming(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EventResponse>> mine(Principal p) {
        return ResponseEntity.ok(eventService.getMyEvents(p.getName()));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EventResponse> create(
            @Valid @RequestBody EventRequest req, Principal p) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.create(req, p.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EventResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody EventRequest req, Principal p) {
        return ResponseEntity.ok(eventService.update(id, req, p.getName()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> cancel(@PathVariable UUID id, Principal p) {
        eventService.cancel(id, p.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Principal p) {
        eventService.delete(id, p.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> register(@PathVariable UUID id, Principal p) {
        eventService.register(id, p.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> unregister(@PathVariable UUID id, Principal p) {
        eventService.unregister(id, p.getName());
        return ResponseEntity.noContent().build();
    }
}