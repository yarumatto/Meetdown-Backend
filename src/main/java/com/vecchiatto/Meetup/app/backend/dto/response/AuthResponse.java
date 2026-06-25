package com.vecchiatto.Meetup.app.backend.dto.response;

import com.vecchiatto.Meetup.app.backend.enums.Role;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class AuthResponse {
    private String token;
    private String tokenType;
    private long   expiresIn;
    private UUID   userId;
    private String username;
    private String email;
    private Role   role;
}