package es.subsonic.espacios.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.subsonic.espacios.clients.EventosClient;
import es.subsonic.espacios.dao.EspacioDAO;
import es.subsonic.espacios.dao.FiltroEspacios;
import es.subsonic.espacios.dao.ServicioDAO;
import es.subsonic.espacios.models.dto.Espacio;
import es.subsonic.espacios.models.dto.EspacioRequest;
import es.subsonic.espacios.models.dto.Mensaje;
import es.subsonic.espacios.models.entities.EspacioDB;

@Service
public class EspacioService {

    static final String NO_ENCONTRADO = "Espacio no encontrado";

    private final EspacioDAO espacios;
    private final ServicioDAO servicios;
    private final EventosClient eventos;

    public EspacioService(EspacioDAO espacios, ServicioDAO servicios, EventosClient eventos) {
        this.espacios = espacios;
        this.servicios = servicios;
        this.eventos = eventos;
    }

    /** Si se filtra por un festival que no existe en Eventos, no hay espacios. */
    public List<Espacio> buscar(FiltroEspacios filtro) {
        if (filtro.precioMin() != null && filtro.precioMax() != null && filtro.precioMin() > filtro.precioMax()) {
            throw ErrorServicio.peticionInvalida("precio_min no puede ser mayor que precio_max");
        }
        if (filtro.idFestival() != null && eventos.configurado() && !eventos.existeFestival(filtro.idFestival())) {
            return List.of();
        }
        return espacios.buscar(filtro).stream().map(this::conServicios).toList();
    }

    public Espacio obtener(int id) {
        return espacios.buscar(id).map(this::conServicios)
                .orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADO));
    }

    /** Solo administradores (lo comprueba el controlador). El festival debe existir en Eventos. */
    @Transactional
    public Espacio crear(EspacioRequest peticion) {
        comprobarFestival(peticion.idFestival());
        EspacioDB espacio = espacios.crear(fila(null, peticion));
        if (peticion.servicios() != null) {
            servicios.reemplazar(espacio.id(), limpiar(peticion.servicios()));
        }
        return conServicios(espacio);
    }

    /** Si no se envían servicios, el espacio mantiene los que tenía. */
    @Transactional
    public Espacio actualizar(int id, EspacioRequest peticion) {
        if (peticion.id() != null && peticion.id() != id) {
            throw ErrorServicio.peticionInvalida("El id del cuerpo no coincide con el de la URL");
        }
        if (!espacios.existe(id)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        comprobarFestival(peticion.idFestival());
        espacios.actualizar(fila(id, peticion));
        if (peticion.servicios() != null) {
            servicios.reemplazar(id, limpiar(peticion.servicios()));
        }
        return obtener(id);
    }

    public Mensaje eliminar(int id) {
        if (!espacios.eliminar(id)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        return new Mensaje("Espacio eliminado correctamente");
    }

    public List<String> servicios(int id) {
        if (!espacios.existe(id)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        return servicios.listarPorEspacio(id);
    }

    /** Si el espacio ya tenía el servicio, no se repite. */
    @Transactional
    public String asociarServicio(int id, String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw ErrorServicio.peticionInvalida("Solicitud incorrecta: el servicio no puede estar vacío");
        }
        if (!espacios.existe(id)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        servicios.anadir(id, nombre.trim());
        return nombre.trim();
    }

    private void comprobarFestival(int idFestival) {
        if (eventos.configurado() && !eventos.existeFestival(idFestival)) {
            throw ErrorServicio.peticionInvalida("El festival " + idFestival + " no existe");
        }
    }

    private Espacio conServicios(EspacioDB espacio) {
        return Mappers.espacio(espacio, servicios.listarPorEspacio(espacio.id()));
    }

    private static List<String> limpiar(List<String> nombres) {
        return nombres.stream().map(String::trim).distinct().toList();
    }

    private static EspacioDB fila(Integer id, EspacioRequest p) {
        return new EspacioDB(id, p.tipo().trim(), vacioANull(p.tamano()), vacioANull(p.ubicacion()),
                vacioANull(p.dimensiones()), p.precio(), p.capacidadMaxima(), p.disponibilidad(), p.idFestival(),
                p.descripcion());
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
