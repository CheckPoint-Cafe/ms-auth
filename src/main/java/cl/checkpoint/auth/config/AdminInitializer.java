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

/**
 * Crea el usuario administrador inicial si no existe y, si ya existe, alinea su clave con
 * {@code auth.admin.password}. Asi el secret (Docker secret / GitHub Secret) es la fuente de
 * verdad: rotar ADMIN_PASSWORD y reiniciar ms-auth basta para cambiar la clave del admin.
 */
@Component
public class AdminInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    /** Debe coincidir con @Size(min = 6) de CredencialesRequest; si no, el admin no podria iniciar sesion. */
    static final int LARGO_MINIMO = 6;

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
        if (this.password.length() < LARGO_MINIMO) {
            throw new IllegalStateException("auth.admin.password debe tener al menos " + LARGO_MINIMO
                    + " caracteres: el login rechaza claves mas cortas (HTTP 400)");
        }
    }

    @Override
    public void run(String... args) {
        repo.findByUsername(username).ifPresentOrElse(admin -> {
            if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
                admin.cambiarPasswordHash(passwordEncoder.encode(password));
                repo.save(admin);
                log.info("Clave del usuario administrador '{}' actualizada desde la configuracion", username);
            }
        }, () -> {
            repo.save(new Usuario(username, passwordEncoder.encode(password), AuthService.ROL_ADMIN));
            log.info("Usuario administrador '{}' creado", username);
        });
    }
}
