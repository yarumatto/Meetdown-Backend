package com.vecchiatto.Meetup.app.backend.dto.response;

import com.vecchiatto.Meetup.app.backend.enums.EventStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class EventResponse {
    private UUID          id;
    private String        title;
    private String        description;
    private String        location;
    private LocalDateTime eventDate;
    private int           maxAttendees;
    private int           attendeeCount;
    private boolean       full;
    private EventStatus   status;
    private UUID          organizerId;
    private String        organizerUsername;
    private UUID          categoryId;
    private String        categoryName;
    private LocalDateTime createdAt;
}