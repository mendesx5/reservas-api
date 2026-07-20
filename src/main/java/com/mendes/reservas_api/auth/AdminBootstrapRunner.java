package com.mendes.reservas_api.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UsuarioAdminRepository usuarioAdminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-bootstrap.email}")
    private final String emailBootstrap;

    @Value("${app.admin-bootstrap.senha}")
    private final String senhaBootstrap;

    @Override
    public void run(String... args) {
        if (emailBootstrap == null || emailBootstrap.isBlank() || senhaBootstrap == null || senhaBootstrap.isBlank()) {
            return;
        }

        if (usuarioAdminRepository.findByEmail(emailBootstrap).isPresent()) {
            return;
        }

        UsuarioAdmin usuario = new UsuarioAdmin();
        usuario.setEmail(emailBootstrap);
        usuario.setSenhaHash(passwordEncoder.encode(senhaBootstrap));
        usuarioAdminRepository.save(usuario);

        log.info("Usuario admin inicial criado para o email configurado em ADMIN_EMAIL");
    }
}
