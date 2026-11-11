package es.subsonic.eventos.dao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import es.subsonic.eventos.models.entities.PaseDB;

/** Acceso a los pases. */
public interface PaseDAO {

    List<PaseDB> listar();

    Optional<PaseDB> buscar(int idPase);

    /** Pases asociados a un festival. */
    List<PaseDB> listarPorFestival(int idFestival);

    /** De los ids indicados, devuelve los que no existen. */
    List<Integer> idsInexistentes(Collection<Integer> idsPases);

    /** Inserta el pase y lo devuelve con su id. */
    PaseDB crear(PaseDB pase);

    /** Devuelve false si el pase no existe. */
    boolean actualizar(PaseDB pase);

    /** Devuelve false si el pase no existe. */
    boolean eliminar(int idPase);
}
