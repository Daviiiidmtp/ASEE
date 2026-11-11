package es.subsonic.espacios.services;

import java.util.List;

import es.subsonic.espacios.models.dto.AlquilerResponse;
import es.subsonic.espacios.models.dto.Espacio;
import es.subsonic.espacios.models.dto.ResumenEspacio;
import es.subsonic.espacios.models.entities.AlquilerDB;
import es.subsonic.espacios.models.entities.EspacioDB;

/** Conversión de entidades de la base de datos a los DTO de la especificación. */
public final class Mappers {

    private Mappers() {
    }

    public static Espacio espacio(EspacioDB e, List<String> servicios) {
        return new Espacio(e.id(), e.tipo(), e.tamano(), e.ubicacion(), e.dimensiones(), e.precio(),
                e.capacidadMaxima(), e.disponibilidad(), e.idFestival(), e.descripcion(), servicios);
    }

    public static AlquilerResponse alquiler(AlquilerDB a) {
        // dimensiones es obligatorio en ResumenEspacio: si el espacio no las tenía, va vacío
        ResumenEspacio resumen = new ResumenEspacio(a.precioEspacio(),
                a.dimensionesEspacio() == null ? "" : a.dimensionesEspacio());
        return new AlquilerResponse(a.idAlquiler(), a.proveedorId(), a.eventoId(), a.negocio(), a.contacto(),
                a.fechaIni(), a.fechaFin(), a.comentarios(), a.estado(), resumen);
    }
}
