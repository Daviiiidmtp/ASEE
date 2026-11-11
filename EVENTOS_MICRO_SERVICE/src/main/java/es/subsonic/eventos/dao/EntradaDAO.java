package es.subsonic.eventos.dao;

import java.util.List;
import java.util.Optional;

import es.subsonic.eventos.models.entities.EntradaDB;

/** Acceso a las entradas. */
public interface EntradaDAO {

    List<EntradaDB> listar();

    Optional<EntradaDB> buscar(String idEntrada);

    void crear(EntradaDB entrada);

    /** Devuelve false si la entrada no existe. */
    boolean actualizar(EntradaDB entrada);

    /** Devuelve false si la entrada no existe. */
    boolean eliminar(String idEntrada);
}
