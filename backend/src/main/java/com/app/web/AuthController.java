package com.app.web;

import com.app.domain.UserEntity;
import com.app.repository.UserRepository;
import com.app.service.JwtService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @GetMapping("/google/url")
    public String googleUrl() {
        return "/oauth2/authorization/google";
    }

    @PostMapping("/google/mock-register")
    public TokenResponse mockGoogleRegister(@RequestBody GoogleRegisterRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseGet(UserEntity::new);
        user.setEmail(request.email());
        user.setDisplayName(request.displayName());
        user.setGoogleSubject("google:" + request.email());
        userRepository.save(user);
        return new TokenResponse(jwtService.issueToken(request.email()));
    }

    public record GoogleRegisterRequest(@Email String email, @NotBlank String displayName) {
    }

    public record TokenResponse(String accessToken) {
    }
}
