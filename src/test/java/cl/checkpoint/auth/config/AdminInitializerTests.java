package cl.checkpoint.auth.config;

import cl.checkpoint.auth.model.Usuario;
import cl.checkpoint.auth.repository.UsuarioRepository;
import cl.checkpoint.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:admininittest;DB_CLOSE_DELAY=-1")
class AdminInitializerTests {

    @Autowired
    UsuarioRepository repo;

    @Autowired
    PasswordEncoder encoder;

    private Usuario admin() {
        return repo.findByUsername("admin").orElseThrow();
    }

    @Test
    void alineaLaClaveDelAdminExistenteConLaConfiguracion() {
        // Simula un admin creado con una clave anterior (p. ej. antes de rotar ADMIN_PASSWORD)
        Usuario admin = admin();
        admin.cambiarPasswordHash(encoder.encode("clave-anterior"));
        repo.save(admin);

        new AdminInitializer(repo, encoder, "admin", "clave-nueva-123").run();

        assertThat(encoder.matches("clave-nueva-123", admin().getPasswordHash())).isTrue();
        assertThat(admin().getRol()).isEqualTo(AuthService.ROL_ADMIN);
        assertThat(repo.count()).isEqualTo(1);
    }

    @Test
    void noCambiaElHashSiLaClaveYaCoincide() {
        new AdminInitializer(repo, encoder, "admin", "otra-clave-456").run();
        String hash = admin().getPasswordHash();

        new AdminInitializer(repo, encoder, "admin", "otra-clave-456").run();

        assertThat(admin().getPasswordHash()).isEqualTo(hash);
    }

    @Test
    void rechazaClavesQueElLoginNoAceptaria() {
        assertThatThrownBy(() -> new AdminInitializer(repo, encoder, "admin", "abc"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("al menos 6");
        assertThatThrownBy(() -> new AdminInitializer(repo, encoder, "admin", "  abcd \n"))
                .isInstanceOf(IllegalStateException.class);
    }
}
