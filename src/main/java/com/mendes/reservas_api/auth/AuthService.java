package com.mendes.reservas_api.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioAdminRepository usuarioAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioAdminRepository usuarioAdminRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioAdminRepository = usuarioAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String autenticar(String email, String senha) {
        UsuarioAdmin usuario = usuarioAdminRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Email ou senha incorretos"));

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new BadCredentialsException("Email ou senha incorretos");
        }

        return jwtService.gerarToken(usuario.getEmail());
    }
}
