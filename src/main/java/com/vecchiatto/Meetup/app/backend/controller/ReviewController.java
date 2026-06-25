package com.vecchiatto.Meetup.app.backend.controller;

import com.vecchiatto.Meetup.app.backend.dto.request.ReviewRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.ReviewResponse;
import com.vecchiatto.Meetup.app.backend.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events/{eventId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // GET public — tout le monde voit les reviews
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getAll(@PathVariable UUID eventId) {
        return ResponseEntity.ok(reviewService.getByEvent(eventId));
    }

    // GET ma review sur cet event
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReviewResponse> getMine(
            @PathVariable UUID eventId, Principal p) {
        ReviewResponse r = reviewService.getMyReview(eventId, p.getName());
        return r != null ? ResponseEntity.ok(r) : ResponseEntity.noContent().build();
    }

    // POST poster une review
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReviewResponse> create(
            @PathVariable UUID eventId,
            @Valid @RequestBody ReviewRequest req,
            Principal p) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(eventId, req, p.getName()));
    }

    // DELETE supprimer sa review
    @DeleteMapping("/{reviewId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(
            @PathVariable UUID eventId,
            @PathVariable UUID reviewId,
            Principal p) {
        reviewService.delete(reviewId, p.getName());
        return ResponseEntity.noContent().build();
    }
}
