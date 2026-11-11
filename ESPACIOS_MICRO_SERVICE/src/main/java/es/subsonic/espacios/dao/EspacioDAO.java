package es.subsonic.espacios.dao;

import java.util.List;
import java.util.Optional;

import es.subsonic.espacios.models.entities.EspacioDB;

/** Acceso a los espacios. */
public interface EspacioDAO {

    /** Espacios que cumplen los filtros (los textos sin distinguir mayúsculas). */
    List<EspacioDB> buscar(FiltroEspacios filtro);

    Optional<EspacioDB> buscar(int id);

    boolean existe(int id);

    /** Inserta el espacio y lo devuelve con el id que le da la base de datos. */
    EspacioDB crear(EspacioDB espacio);

    /** Devuelve false si el espacio no existe. */
    boolean actualizar(EspacioDB espacio);

    /** Devuelve false si el espacio no existe. */
    boolean eliminar(int id);
}
