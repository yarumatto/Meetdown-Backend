package com.vecchiatto.Meetup.app.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank @Email(message = "Format email invalide")
    private String email;

    @NotBlank
    @Size(min = 8, max = 100, message = "8 caractères minimum")
    private String password;
}
