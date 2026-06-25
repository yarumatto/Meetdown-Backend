package com.vecchiatto.Meetup.app.backend.dto.response;

import com.vecchiatto.Meetup.app.backend.enums.RegistrationStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class RegistrationResponse {
    private UUID               id;
    private UUID               eventId;
    private String             eventTitle;
    private LocalDateTime      eventDate;
    private UUID               userId;
    private String             username;
    private RegistrationStatus status;
    private LocalDateTime      registeredAt;
}