package com.vecchiatto.Meetup.app.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "La note est obligatoire")
    @Min(value = 1, message = "Note minimum : 1")
    @Max(value = 5, message = "Note maximum : 5")
    private Integer rating;

    @Size(max = 1000, message = "1000 caractères maximum")
    private String content;
}