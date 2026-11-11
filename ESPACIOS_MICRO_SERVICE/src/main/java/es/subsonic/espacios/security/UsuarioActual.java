package es.subsonic.espacios.security;

/**
 * Quién hace la petición.
 *
 * @param token token Bearer recibido
 * @param id    id de la cuenta en Usuario; null si no se ha consultado a Usuario (modo desarrollo)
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

    /** True si proveedorId (identificador o correo del proveedor) es el de esta cuenta. */
    public boolean esElProveedor(String proveedorId) {
        if (proveedorId == null) {
            return false;
        }
        String valor = proveedorId.trim();
        return (id != null && id.equals(valor)) || (email != null && email.equalsIgnoreCase(valor));
    }
}
