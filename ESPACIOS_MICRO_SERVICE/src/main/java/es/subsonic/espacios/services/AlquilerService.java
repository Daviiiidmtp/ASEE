package es.subsonic.espacios.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.subsonic.espacios.clients.EventosClient;
import es.subsonic.espacios.dao.AlquilerDAO;
import es.subsonic.espacios.dao.EspacioDAO;
import es.subsonic.espacios.models.dto.AlquilerRequest;
import es.subsonic.espacios.models.dto.AlquilerResponse;
import es.subsonic.espacios.models.dto.EstadoAlquilerRequest;
import es.subsonic.espacios.models.entities.AlquilerDB;
import es.subsonic.espacios.models.entities.EspacioDB;
import es.subsonic.espacios.security.UsuarioActual;

@Service
public class AlquilerService {

    static final String NO_ENCONTRADO = "Alquiler no encontrado";
    private static final String PENDIENTE = "pendiente";
    private static final String CONFIRMADO = "confirmado";
    private static final String CANCELADO = "cancelado";

    private final AlquilerDAO alquileres;
    private final EspacioDAO espacios;
    private final EventosClient eventos;

    public AlquilerService(AlquilerDAO alquileres, EspacioDAO espacios, EventosClient eventos) {
        this.alquileres = alquileres;
        this.espacios = espacios;
        this.eventos = eventos;
    }

    /**
     * Solicitud de alquiler. La hace un proveedor a su nombre (o un administrador), el
     * festival es el del espacio, el espacio está disponible y no tiene otro alquiler
     * pendiente o confirmado en esas fechas. Se crea pendiente.
     */
    @Transactional
    public AlquilerResponse solicitar(int idEspacio, AlquilerRequest peticion, UsuarioActual usuario) {
        if (!usuario.esAdmin() && !usuario.esProveedor()) {
            throw ErrorServicio.accesoDenegado("Solo los proveedores pueden solicitar alquileres");
        }
        if (!usuario.esAdmin() && !usuario.esElProveedor(peticion.proveedorId())) {
            throw ErrorServicio.accesoDenegado("Solo puedes solicitar alquileres a tu nombre");
        }
        EspacioDB espacio = espacios.buscar(idEspacio)
                .orElseThrow(() -> ErrorServicio.noEncontrado(EspacioService.NO_ENCONTRADO));
        if (!peticion.fechaFin().isAfter(peticion.fechaIni())) {
            throw ErrorServicio.peticionInvalida("fecha_fin debe ser posterior a fecha_ini");
        }
        if (peticion.eventoId() != espacio.idFestival()) {
            throw ErrorServicio.peticionInvalida("El espacio no pertenece al festival " + peticion.eventoId());
        }
        if (eventos.configurado() && !eventos.existeFestival(peticion.eventoId())) {
            throw ErrorServicio.peticionInvalida("El festival " + peticion.eventoId() + " no existe");
        }
        if (!espacio.disponibilidad()) {
            throw ErrorServicio.peticionInvalida("El espacio no está disponible");
        }
        if (alquileres.haySolapamiento(idEspacio, peticion.fechaIni(), peticion.fechaFin())) {
            throw ErrorServicio.peticionInvalida("El espacio ya está alquilado en esas fechas");
        }
        AlquilerDB alquiler = alquileres.crear(new AlquilerDB(null, idEspacio, peticion.proveedorId().trim(),
                peticion.eventoId(), peticion.negocio(), peticion.contacto(), peticion.fechaIni(),
                peticion.fechaFin(), peticion.comentarios(), PENDIENTE, espacio.precio(), espacio.dimensiones()));
        return Mappers.alquiler(alquiler);
    }

    /** El administrador ve todos los alquileres del espacio y un proveedor solo los suyos. */
    public List<AlquilerResponse> deEspacio(int idEspacio, UsuarioActual usuario) {
        if (!usuario.esAdmin() && !usuario.esProveedor()) {
            throw ErrorServicio.accesoDenegado("Acceso denegado");
        }
        if (!espacios.existe(idEspacio)) {
            throw ErrorServicio.noEncontrado(EspacioService.NO_ENCONTRADO);
        }
        return alquileres.listarPorEspacio(idEspacio).stream()
                .filter(a -> usuario.esAdmin() || usuario.esElProveedor(a.proveedorId()))
                .map(Mappers::alquiler).toList();
    }

    /** Solo el proveedor del alquiler o un administrador. */
    public AlquilerResponse obtener(int idAlquiler, UsuarioActual usuario) {
        AlquilerDB alquiler = buscar(idAlquiler);
        if (!usuario.esAdmin() && !usuario.esElProveedor(alquiler.proveedorId())) {
            throw ErrorServicio.accesoDenegado("Acceso denegado");
        }
        return Mappers.alquiler(alquiler);
    }

    /**
     * Cambia el estado de un alquiler.
     * - Un administrador puede poner cualquier estado.
     * - El proveedor solo puede cancelar su alquiler pendiente o confirmado.
     */
    public AlquilerResponse cambiarEstado(int idAlquiler, EstadoAlquilerRequest peticion, UsuarioActual usuario) {
        AlquilerDB actual = buscar(idAlquiler);
        String estado = peticion.estado();
        if (!usuario.esAdmin()) {
            if (!usuario.esElProveedor(actual.proveedorId())) {
                throw ErrorServicio.accesoDenegado("Acceso denegado");
            }
            if (!CANCELADO.equals(estado)) {
                throw ErrorServicio.accesoDenegado("Solo puedes cancelar tu alquiler");
            }
            if (!PENDIENTE.equals(actual.estado()) && !CONFIRMADO.equals(actual.estado())) {
                throw ErrorServicio.peticionInvalida("Solo se puede cancelar un alquiler pendiente o confirmado"
                        + " (estado actual: " + actual.estado() + ")");
            }
        }
        alquileres.cambiarEstado(idAlquiler, estado);
        return Mappers.alquiler(buscar(idAlquiler));
    }

    /**
     * Alquileres de un proveedor. El administrador puede consultar los de cualquiera.
     * Cualquier otro usuario tiene que tener rol proveedor y pedir los suyos (su identificador).
     */
    public List<AlquilerResponse> deProveedor(String idProveedor, UsuarioActual usuario) {
        if (!usuario.esAdmin() && !usuario.esElProveedor(idProveedor)) {
            throw ErrorServicio.accesoDenegado("Acceso denegado");
        }
        return alquileres.listarPorProveedor(idProveedor).stream().map(Mappers::alquiler).toList();
    }

    private AlquilerDB buscar(int idAlquiler) {
        return alquileres.buscar(idAlquiler).orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADO));
    }
}
