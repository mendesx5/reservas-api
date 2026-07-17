package com.mendes.reservas_api.auth;

import com.mendes.reservas_api.auth.dto.LoginRequest;
import com.mendes.reservas_api.auth.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.autenticar(request.email(), request.senha());
        return new LoginResponse(token);
    }
}
