package cl.checkpoint.auth.service;

import cl.checkpoint.auth.dto.CredencialesRequest;
import cl.checkpoint.auth.dto.TokenResponse;
import cl.checkpoint.auth.model.Usuario;
import cl.checkpoint.auth.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    public static final String ROL_USER = "USER";
    public static final String ROL_ADMIN = "ADMIN";

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository repo, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Usuario registrar(CredencialesRequest req) {
        if (repo.existsByUsername(req.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        return repo.save(new Usuario(req.username(), passwordEncoder.encode(req.password()), ROL_USER));
    }

    public TokenResponse login(CredencialesRequest req) {
        Usuario usuario = repo.findByUsername(req.username())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));
        return new TokenResponse(tokenService.generar(usuario), "Bearer", tokenService.expiracionSegundos());
    }
}
