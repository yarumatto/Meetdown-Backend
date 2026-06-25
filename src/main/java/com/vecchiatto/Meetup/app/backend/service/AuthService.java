package com.vecchiatto.Meetup.app.backend.service;

import com.vecchiatto.Meetup.app.backend.dto.request.AuthRequest;
import com.vecchiatto.Meetup.app.backend.dto.request.RegisterRequest;
import com.vecchiatto.Meetup.app.backend.dto.response.AuthResponse;
import com.vecchiatto.Meetup.app.backend.entity.User;
import com.vecchiatto.Meetup.app.backend.enums.Role;
import com.vecchiatto.Meetup.app.backend.exception.BusinessException;
import com.vecchiatto.Meetup.app.backend.repository.UserRepository;
import com.vecchiatto.Meetup.app.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthService {

    private final UserRepository     userRepo;
    private final PasswordEncoder    encoder;
    private final JwtService         jwtService;
    private final AuthenticationManager authManager;

    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail()))
            throw new BusinessException("Email déjà utilisé : " + req.getEmail());
        if (userRepo.existsByUsername(req.getUsername()))
            throw new BusinessException("Nom d'utilisateur déjà pris : " + req.getUsername());

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .role(Role.USER)
                .build();

        userRepo.save(user);
        log.info("Inscription : {}", user.getEmail());
        return buildResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest req) {
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BusinessException("Email ou mot de passe incorrect");
        }
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));
        log.info("Connexion : {}", user.getEmail());
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        return AuthResponse.builder()
                .token(jwtService.generateToken(user.getEmail()))
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs() / 1000)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}