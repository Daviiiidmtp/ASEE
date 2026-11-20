package es.subsonic.eventos.services;

import java.util.List;

import es.subsonic.eventos.models.dto.Entrada;
import es.subsonic.eventos.models.dto.Festival;
import es.subsonic.eventos.models.dto.Horario;
import es.subsonic.eventos.models.dto.Pase;
import es.subsonic.eventos.models.entities.EntradaDB;
import es.subsonic.eventos.models.entities.FestivalDB;
import es.subsonic.eventos.models.entities.PaseDB;

/** Conversión de entidades de la base de datos a los DTO de la especificación. */
public final class Mappers {

    private Mappers() {
    }

    public static Pase pase(PaseDB p) {
        return new Pase(p.idPase(), p.nombre(), p.precio());
    }

    public static Entrada entrada(EntradaDB e) {
        return new Entrada(e.idEntrada(), e.idFestival(), e.evento(), e.fecha(), e.lugar(), e.tipo(), e.precio(),
                e.estado(), e.compradorNombre(), e.compradorEmail(), e.codigoQr(), e.solicitudCancelacion());
    }

    public static Festival festival(FestivalDB f, List<Horario> horarios, List<PaseDB> pases, int entradasVendidas) {
        return new Festival(f.idFestival(), f.nombreEvento(), f.fechaInicio(), f.fechaFin(), f.ubicacion(),
                f.espaciosUtilizados(), horarios, f.patrocinadores(), f.descripcion(), f.urlImagen(),
                pases.stream().map(Mappers::pase).toList(), entradasVendidas);
    }
}
