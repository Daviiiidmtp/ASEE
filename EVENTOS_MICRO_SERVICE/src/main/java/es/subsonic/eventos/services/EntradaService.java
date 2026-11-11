package es.subsonic.eventos.services;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;

import es.subsonic.eventos.dao.EntradaDAO;
import es.subsonic.eventos.dao.FestivalDAO;
import es.subsonic.eventos.dao.PaseDAO;
import es.subsonic.eventos.models.dto.Entrada;
import es.subsonic.eventos.models.dto.EntradaRequest;
import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.models.entities.EntradaDB;
import es.subsonic.eventos.models.entities.PaseDB;
import es.subsonic.eventos.security.UsuarioActual;

@Service
public class EntradaService {

    static final String NO_ENCONTRADA = "Entrada no encontrada";
    private static final String ACTIVA = "activa";

    private final EntradaDAO entradas;
    private final FestivalDAO festivales;
    private final PaseDAO pases;

    public EntradaService(EntradaDAO entradas, FestivalDAO festivales, PaseDAO pases) {
        this.entradas = entradas;
        this.festivales = festivales;
        this.pases = pases;
    }

    public List<Entrada> listar() {
        return entradas.listar().stream().map(Mappers::entrada).toList();
    }

    /** Solo el comprador o un administrador. */
    public Entrada obtener(String idEntrada, UsuarioActual usuario) {
        EntradaDB entrada = entradas.buscar(idEntrada)
                .orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADA));
        if (!usuario.esAdmin() && !esSuya(usuario, entrada.compradorEmail())) {
            throw ErrorServicio.accesoDenegado("Acceso denegado");
        }
        return Mappers.entrada(entrada);
    }

    /**
     * Compra de una entrada: el festival debe existir, el tipo debe ser un pase del
     * festival con ese precio y un cliente solo compra a su nombre.
     */
    public Entrada crear(EntradaRequest peticion, UsuarioActual usuario) {
        if (!festivales.existe(peticion.idFestival())) {
            throw ErrorServicio.noEncontrado("Festival no encontrado");
        }
        PaseDB pase = pases.listarPorFestival(peticion.idFestival()).stream()
                .filter(p -> p.nombre().equalsIgnoreCase(peticion.tipo().trim()))
                .findFirst()
                .orElseThrow(() -> ErrorServicio.peticionInvalida(
                        "El tipo '" + peticion.tipo() + "' no es un pase de este festival"));
        if (Math.abs(pase.precio() - peticion.precio()) > 0.005) {
            throw ErrorServicio.peticionInvalida(
                    "El precio no coincide con el del pase '" + pase.nombre() + "' (" + pase.precio() + ")");
        }
        if (!usuario.esAdmin() && usuario.email() != null && !esSuya(usuario, peticion.compradorEmail())) {
            throw ErrorServicio.accesoDenegado("Solo puedes comprar entradas a tu nombre");
        }

        // Un cliente siempre compra una entrada activa; un administrador puede indicar el estado.
        String estado = usuario.esAdmin() && peticion.estado() != null ? peticion.estado() : ACTIVA;
        boolean solicitud = usuario.esAdmin() && Boolean.TRUE.equals(peticion.solicitudCancelacion());

        String codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        EntradaDB entrada = new EntradaDB("entrada-" + codigo, peticion.idFestival(), peticion.evento().trim(),
                peticion.fecha().trim(), peticion.lugar().trim(), pase.nombre(), pase.precio(), estado,
                peticion.compradorNombre().trim(), peticion.compradorEmail().trim(),
                "QR-" + codigo.toUpperCase(Locale.ROOT), solicitud);
        entradas.crear(entrada);
        return Mappers.entrada(entrada);
    }

    /** Solo administradores (lo comprueba el controlador). */
    public Entrada actualizar(String idEntrada, EntradaRequest peticion) {
        EntradaDB actual = entradas.buscar(idEntrada)
                .orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADA));
        if (!festivales.existe(peticion.idFestival())) {
            throw ErrorServicio.peticionInvalida("El festival " + peticion.idFestival() + " no existe");
        }
        EntradaDB entrada = new EntradaDB(idEntrada, peticion.idFestival(), peticion.evento().trim(),
                peticion.fecha().trim(), peticion.lugar().trim(), peticion.tipo().trim(), peticion.precio(),
                peticion.estado() != null ? peticion.estado() : actual.estado(),
                peticion.compradorNombre().trim(), peticion.compradorEmail().trim(), actual.codigoQr(),
                peticion.solicitudCancelacion() != null ? peticion.solicitudCancelacion()
                        : actual.solicitudCancelacion());
        entradas.actualizar(entrada);
        return Mappers.entrada(entrada);
    }

    public Mensaje eliminar(String idEntrada) {
        if (!entradas.eliminar(idEntrada)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADA);
        }
        return new Mensaje("Entrada eliminada correctamente");
    }

    private static boolean esSuya(UsuarioActual usuario, String email) {
        return usuario.email() != null && usuario.email().equalsIgnoreCase(email);
    }
}
