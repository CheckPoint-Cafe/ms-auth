package cl.checkpoint.auth.dto;

import java.util.List;

public record UsuarioResponse(String username, List<String> roles) {
}
