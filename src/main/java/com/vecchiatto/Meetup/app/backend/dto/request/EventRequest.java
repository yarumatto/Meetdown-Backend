package com.vecchiatto.Meetup.app.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class EventRequest {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 5, max = 100)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotBlank(message = "Le lieu est obligatoire")
    private String location;

    @NotNull(message = "La date est obligatoire")
    @Future(message = "La date doit être dans le futur")
    private LocalDateTime eventDate;

    @Min(0)
    private int maxAttendees = 0;

    private UUID categoryId;
}