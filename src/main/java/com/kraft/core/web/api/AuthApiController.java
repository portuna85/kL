package com.kraft.core.web.api;

import com.kraft.core.service.auth.AuthService;
import com.kraft.core.web.api.auth.AuthTokenResponse;
import com.kraft.core.web.api.auth.LoginRequest;
import com.kraft.core.web.api.auth.MeResponse;
import com.kraft.core.web.api.auth.SignupRequest;
import com.kraft.core.web.auth.CurrentMemberId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;

    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthTokenResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public MeResponse me(@CurrentMemberId Long memberId) {
        return authService.me(memberId);
    }
}
