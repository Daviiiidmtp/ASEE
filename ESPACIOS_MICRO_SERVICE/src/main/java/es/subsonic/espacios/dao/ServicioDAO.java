package es.subsonic.espacios.dao;

import java.util.List;

/** Acceso a los servicios de instalación de cada espacio. */
public interface ServicioDAO {

    /** Servicios del espacio en el orden en que se añadieron. */
    List<String> listarPorEspacio(int idEspacio);

    /** Añade el servicio al espacio si no lo tenía ya. */
    void anadir(int idEspacio, String nombre);

    /** Sustituye todos los servicios del espacio por los indicados. */
    void reemplazar(int idEspacio, List<String> nombres);
}
