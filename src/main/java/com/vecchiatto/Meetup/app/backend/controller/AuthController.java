package com.vecchiatto.Meetup.app.backend.controller;

import com.vecchiatto.Meetup.app.backend.dto.request.AuthRequest;
import com.vecchiatto.Meetup.app.backend.dto.request.RegisterRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.AuthResponse;
import com.vecchiatto.Meetup.app.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}