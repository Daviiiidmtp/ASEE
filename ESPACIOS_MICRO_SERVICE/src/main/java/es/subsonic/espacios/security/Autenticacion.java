package es.subsonic.espacios.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import es.subsonic.espacios.clients.UsuarioClient;
import es.subsonic.espacios.config.EspaciosProperties;
import es.subsonic.espacios.services.ErrorServicio;

/**
 * Identifica al usuario a partir de la cabecera Authorization.
 *
 * Modos (por orden):
 * 1. ADMIN_TOKEN: si el token coincide, es administrador (desarrollo y tests).
 * 2. USUARIO_URL: se valida el token con GET /users del microservicio de Usuario.
 * 3. Ninguno: cualquier Bearer se acepta como administrador (solo desarrollo, se avisa al arrancar).
 */
@Component
public class Autenticacion {

    private static final Logger log = LoggerFactory.getLogger(Autenticacion.class);

    private final UsuarioClient usuarios;
    private final String adminToken;

    public Autenticacion(UsuarioClient usuarios, EspaciosProperties propiedades) {
        this.usuarios = usuarios;
        this.adminToken = EspaciosProperties.tieneValor(propiedades.adminToken()) ? propiedades.adminToken() : null;
    }

    /** Cualquier usuario identificado; 401 si falta el token o no es válido. */
    public UsuarioActual requerirUsuario(String authorization) {
        String token = extraerToken(authorization);
        if (adminToken != null && adminToken.equals(token)) {
            return new UsuarioActual(token, null, null, "admin");
        }
        if (usuarios.configurado()) {
            UsuarioClient.UsuarioRemoto usuario = usuarios.usuarioDelToken(token);
            return new UsuarioActual(token, usuario.id(), usuario.email(), usuario.rol());
        }
        if (adminToken != null) {
            // Sin Usuario no se puede saber quién es: se trata como cliente sin email conocido.
            return new UsuarioActual(token, null, null, "cliente");
        }
        return new UsuarioActual(token, null, null, "admin");
    }

    /** Solo administradores; 401 sin token válido, 403 si no es admin. */
    public UsuarioActual requerirAdmin(String authorization) {
        UsuarioActual usuario = requerirUsuario(authorization);
        if (!usuario.esAdmin()) {
            throw ErrorServicio.accesoDenegado("Acceso denegado (Requiere permisos de Administrador)");
        }
        return usuario;
    }

    private static String extraerToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw ErrorServicio.noAutorizado();
        }
        String token = authorization.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw ErrorServicio.noAutorizado();
        }
        return token;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void avisarSiNoHayAutenticacion() {
        if (adminToken == null && !usuarios.configurado()) {
            log.warn("Ni USUARIO_URL ni ADMIN_TOKEN están definidos: cualquier token Bearer se acepta"
                    + " como administrador (solo para desarrollo).");
        }
    }
}
