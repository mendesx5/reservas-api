package com.mendes.reservas_api.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UsuarioAdminRepository usuarioAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final String emailBootstrap;
    private final String senhaBootstrap;

    public AdminBootstrapRunner(
            UsuarioAdminRepository usuarioAdminRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin-bootstrap.email}") String emailBootstrap,
            @Value("${app.admin-bootstrap.senha}") String senhaBootstrap
    ) {
        this.usuarioAdminRepository = usuarioAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailBootstrap = emailBootstrap;
        this.senhaBootstrap = senhaBootstrap;
    }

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
