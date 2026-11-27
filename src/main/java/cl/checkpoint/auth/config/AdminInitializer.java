package cl.checkpoint.auth.config;

import cl.checkpoint.auth.model.Usuario;
import cl.checkpoint.auth.repository.UsuarioRepository;
import cl.checkpoint.auth.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea el usuario administrador inicial si no existe. */
@Component
public class AdminInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminInitializer(UsuarioRepository repo, PasswordEncoder passwordEncoder,
            @Value("${auth.admin.username}") String username,
            @Value("${auth.admin.password}") String password) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password.trim();
    }

    @Override
    public void run(String... args) {
        if (!repo.existsByUsername(username)) {
            repo.save(new Usuario(username, passwordEncoder.encode(password), AuthService.ROL_ADMIN));
            log.info("Usuario administrador '{}' creado", username);
        }
    }
}
