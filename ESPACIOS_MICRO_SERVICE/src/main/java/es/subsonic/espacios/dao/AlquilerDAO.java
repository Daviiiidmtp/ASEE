package es.subsonic.espacios.dao;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import es.subsonic.espacios.models.entities.AlquilerDB;

/** Acceso a las solicitudes de alquiler. */
public interface AlquilerDAO {

    Optional<AlquilerDB> buscar(int idAlquiler);

    List<AlquilerDB> listarPorEspacio(int idEspacio);

    /** Alquileres de un proveedor por su identificador o correo (sin distinguir mayúsculas). */
    List<AlquilerDB> listarPorProveedor(String proveedorId);

    /** True si el espacio tiene un alquiler pendiente o confirmado que se cruza con esas fechas. */
    boolean haySolapamiento(int idEspacio, OffsetDateTime fechaIni, OffsetDateTime fechaFin);

    /** Inserta el alquiler y lo devuelve con su id. */
    AlquilerDB crear(AlquilerDB alquiler);

    /** Devuelve false si el alquiler no existe. */
    boolean cambiarEstado(int idAlquiler, String estado);
}
