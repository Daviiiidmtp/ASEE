package es.subsonic.eventos.dao;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import es.subsonic.eventos.models.entities.FestivalDB;

/** Acceso a los festivales (con sus patrocinadores y pases asociados). */
public interface FestivalDAO {

    List<FestivalDB> listar();

    Optional<FestivalDB> buscar(int idFestival);

    boolean existe(int idFestival);

    /**
     * Festivales que cumplen todos los filtros indicados (los null se ignoran).
     *
     * @param texto     texto en el nombre, la descripción o la ubicación
     * @param desde     el festival termina en esta fecha o después
     * @param hasta     el festival empieza en esta fecha o antes
     * @param ubicacion texto en la ubicación
     */
    List<FestivalDB> buscarPorFiltros(String texto, OffsetDateTime desde, OffsetDateTime hasta, String ubicacion);

    /** Inserta el festival y lo devuelve con su id. */
    FestivalDB crear(FestivalDB festival);

    /** Devuelve false si el festival no existe. */
    boolean actualizar(FestivalDB festival);

    /** Devuelve false si el festival no existe. */
    boolean eliminar(int idFestival);
}
