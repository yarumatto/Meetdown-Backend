package com.vecchiatto.Meetup.app.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class ReviewResponse {
    private UUID          id;
    private int           rating;
    private String        content;
    private UUID          userId;
    private String        username;
    private LocalDateTime createdAt;
}
