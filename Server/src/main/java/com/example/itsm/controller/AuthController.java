package com.example.itsm.controller;

import com.example.itsm.dto.AuthResponseDto;
import com.example.itsm.dto.LoginRequestDto;
import com.example.itsm.dto.RegisterRequestDto;

import com.example.itsm.model.User;
import com.example.itsm.repository.UserRepository;
import com.example.itsm.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody LoginRequestDto request,
            HttpServletRequest httpRequest
    ) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            throw new BadCredentialsException("Email is not registered");
        }

        User user = userOptional.get();

        if (!user.isActive()) {
            throw new BadCredentialsException("Your account is inactive. Please contact admin.");
        }

        AuthResponseDto response = authService.login(request, httpRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(
            @Valid @RequestBody RegisterRequestDto request,
            HttpServletRequest httpRequest
    ) {
        try {
            AuthResponseDto response = authService.register(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(AuthResponseDto.builder()
                            .message("Registration failed: " + e.getMessage())
                            .build());
        }
    }
}