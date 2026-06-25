package com.vecchiatto.Meetup.app.backend.service;

import com.vecchiatto.Meetup.app.backend.dto.request.ReviewRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.ReviewResponse;
import com.vecchiatto.Meetup.app.backend.entity.Review;
import com.vecchiatto.Meetup.app.backend.exception.BusinessException;
import com.vecchiatto.Meetup.app.backend.exception.ForbiddenException;
import com.vecchiatto.Meetup.app.backend.exception.ResourceNotFoundException;
import com.vecchiatto.Meetup.app.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository      reviewRepo;
    private final EventRepository       eventRepo;
    private final UserRepository        userRepo;
    private final RegistrationRepository regRepo;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getByEvent(UUID eventId) {
        return reviewRepo.findByEventId(eventId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ReviewResponse getMyReview(UUID eventId, String email) {
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable"));
        return reviewRepo.findByUserIdAndEventId(user.getId(), eventId)
                .map(this::toDto).orElse(null);
    }

    public ReviewResponse create(UUID eventId, ReviewRequest req, String email) {
        var event = eventRepo.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event introuvable"));
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable"));

        // Vérifications métier
        if (event.getOrganizer().getEmail().equals(email))
            throw new BusinessException("L'organisateur ne peut pas noter son propre événement");

        if (event.getEventDate().isAfter(LocalDateTime.now()))
            throw new BusinessException("Impossible de noter un événement à venir");

        if (reviewRepo.existsByUserIdAndEventId(user.getId(), eventId))
            throw new BusinessException("Vous avez déjà noté cet événement");

        if (!regRepo.existsByUserIdAndEventId(user.getId(), eventId))
            throw new BusinessException("Vous devez avoir participé à cet événement pour le noter");

        return toDto(reviewRepo.save(Review.builder()
                .event(event).user(user)
                .rating(req.getRating())
                .content(req.getContent())
                .build()));
    }

    public void delete(UUID reviewId, String email) {
        var review = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review introuvable"));
        if (!review.getUser().getEmail().equals(email))
            throw new ForbiddenException("Vous ne pouvez supprimer que vos propres reviews");
        reviewRepo.delete(review);
    }

    private ReviewResponse toDto(Review r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .rating(r.getRating())
                .content(r.getContent())
                .userId(r.getUser().getId())
                .username(r.getUser().getUsername())
                .createdAt(r.getCreatedAt())
                .build();
    }
}