package cl.checkpoint.auth.controller;

import cl.checkpoint.auth.dto.CredencialesRequest;
import cl.checkpoint.auth.dto.TokenResponse;
import cl.checkpoint.auth.dto.UsuarioResponse;
import cl.checkpoint.auth.model.Usuario;
import cl.checkpoint.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody CredencialesRequest req) {
        Usuario u = service.registrar(req);
        return new UsuarioResponse(u.getUsername(), List.of(u.getRol()));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody CredencialesRequest req) {
        return service.login(req);
    }

    /** Devuelve los datos del token recibido; sirve para comprobar que el JWT es valido. */
    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal Jwt jwt) {
        return new UsuarioResponse(jwt.getSubject(), jwt.getClaimAsStringList("roles"));
    }
}
