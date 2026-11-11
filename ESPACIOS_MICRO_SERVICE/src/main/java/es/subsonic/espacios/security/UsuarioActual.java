package es.subsonic.espacios.security;

/**
 * Quién hace la petición.
 *
 * @param token token Bearer recibido
 * @param id    identificador de la cuenta en Usuario; null si no se ha consultado a Usuario (modo desarrollo)
 * @param email email de la cuenta; null si no se ha consultado a Usuario (modo desarrollo)
 * @param rol   cliente, proveedor o admin
 */
public record UsuarioActual(String token, String id, String email, String rol) {

    public boolean esAdmin() {
        return "admin".equals(rol);
    }

    public boolean esProveedor() {
        return "proveedor".equals(rol);
    }

    /** True si la cuenta tiene rol proveedor y proveedorId es su identificador de Usuario. */
    public boolean esElProveedor(String proveedorId) {
        return esProveedor() && id != null && proveedorId != null && id.equals(proveedorId.trim());
    }
}
