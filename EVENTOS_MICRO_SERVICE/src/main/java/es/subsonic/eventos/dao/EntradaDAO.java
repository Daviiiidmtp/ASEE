package es.subsonic.eventos.dao;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import es.subsonic.eventos.models.entities.EntradaDB;

/** Acceso a las entradas. */
public interface EntradaDAO {

    List<EntradaDB> listar();

    /** Entradas compradas con ese email (sin distinguir mayúsculas). */
    List<EntradaDB> listarPorComprador(String email);

    Optional<EntradaDB> buscar(String idEntrada);

    /** Entradas no canceladas de cada festival (id_festival -> número). Los festivales sin entradas no aparecen. */
    Map<Integer, Integer> contarVendidasPorFestival();

    /** Entradas no canceladas de un festival. */
    int contarVendidas(int idFestival);

    void crear(EntradaDB entrada);

    /** Devuelve false si la entrada no existe. */
    boolean actualizar(EntradaDB entrada);

    /** Devuelve false si la entrada no existe. */
    boolean eliminar(String idEntrada);
}
