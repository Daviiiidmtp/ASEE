package es.subsonic.eventos.services;

import java.util.List;

import org.springframework.stereotype.Service;

import es.subsonic.eventos.dao.PaseDAO;
import es.subsonic.eventos.models.dto.Mensaje;
import es.subsonic.eventos.models.dto.Pase;
import es.subsonic.eventos.models.dto.PaseRequest;
import es.subsonic.eventos.models.entities.PaseDB;

@Service
public class PaseService {

    static final String NO_ENCONTRADO = "Pase no encontrado";

    private final PaseDAO pases;

    public PaseService(PaseDAO pases) {
        this.pases = pases;
    }

    public List<Pase> listar() {
        return pases.listar().stream().map(Mappers::pase).toList();
    }

    public Pase obtener(int idPase) {
        return pases.buscar(idPase).map(Mappers::pase).orElseThrow(() -> ErrorServicio.noEncontrado(NO_ENCONTRADO));
    }

    public Pase crear(PaseRequest peticion) {
        return Mappers.pase(pases.crear(new PaseDB(null, peticion.nombre().trim(), peticion.precio())));
    }

    public Pase actualizar(int idPase, PaseRequest peticion) {
        PaseDB pase = new PaseDB(idPase, peticion.nombre().trim(), peticion.precio());
        if (!pases.actualizar(pase)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        return Mappers.pase(pase);
    }

    public Mensaje eliminar(int idPase) {
        if (!pases.eliminar(idPase)) {
            throw ErrorServicio.noEncontrado(NO_ENCONTRADO);
        }
        return new Mensaje("Pase eliminado correctamente");
    }
}
