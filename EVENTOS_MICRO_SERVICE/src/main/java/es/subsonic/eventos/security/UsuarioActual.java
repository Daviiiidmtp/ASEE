package es.subsonic.eventos.security;

/**
 * Quién hace la petición.
 *
 * @param token token Bearer recibido (se reenvía a otros microservicios)
 * @param email email de la cuenta; null si no se ha consultado a Usuario (modo desarrollo)
 * @param rol   cliente, proveedor o admin
 */
public record UsuarioActual(String token, String email, String rol) {

    public boolean esAdmin() {
        return "admin".equals(rol);
    }
}
