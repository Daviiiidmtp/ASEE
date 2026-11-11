package es.subsonic.espacios.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import es.subsonic.espacios.models.entities.AlquilerDB;

/** Implementación SQL (JdbcTemplate) de AlquilerDAO. */
@Repository
public class AlquilerDAOSQL implements AlquilerDAO {

    private static final String COLUMNAS = "id_alquiler, id_espacio, proveedor_id, evento_id, negocio, contacto,"
            + " fecha_ini, fecha_fin, comentarios, estado, precio_espacio, dimensiones_espacio";

    private final JdbcTemplate jdbc;

    public AlquilerDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static AlquilerDB fila(ResultSet rs, int numFila) throws SQLException {
        return new AlquilerDB(
                rs.getInt("id_alquiler"),
                rs.getInt("id_espacio"),
                rs.getString("proveedor_id"),
                rs.getInt("evento_id"),
                rs.getString("negocio"),
                rs.getString("contacto"),
                rs.getObject("fecha_ini", OffsetDateTime.class),
                rs.getObject("fecha_fin", OffsetDateTime.class),
                rs.getString("comentarios"),
                rs.getString("estado"),
                rs.getDouble("precio_espacio"),
                rs.getString("dimensiones_espacio"));
    }

    @Override
    public Optional<AlquilerDB> buscar(int idAlquiler) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM alquileres WHERE id_alquiler = ?", AlquilerDAOSQL::fila,
                idAlquiler).stream().findFirst();
    }

    @Override
    public List<AlquilerDB> listarPorEspacio(int idEspacio) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM alquileres WHERE id_espacio = ? ORDER BY id_alquiler",
                AlquilerDAOSQL::fila, idEspacio);
    }

    @Override
    public List<AlquilerDB> listarPorProveedor(String proveedorId) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM alquileres WHERE LOWER(proveedor_id) = LOWER(?)"
                + " ORDER BY id_alquiler", AlquilerDAOSQL::fila, proveedorId.trim());
    }

    @Override
    public boolean haySolapamiento(int idEspacio, OffsetDateTime fechaIni, OffsetDateTime fechaFin) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM alquileres WHERE id_espacio = ?"
                + " AND estado IN ('pendiente', 'confirmado') AND fecha_ini < ? AND fecha_fin > ?",
                Integer.class, idEspacio, fechaFin, fechaIni);
        return total != null && total > 0;
    }

    @Override
    public AlquilerDB crear(AlquilerDB a) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement("INSERT INTO alquileres (id_espacio, proveedor_id,"
                    + " evento_id, negocio, contacto, fecha_ini, fecha_fin, comentarios, estado, precio_espacio,"
                    + " dimensiones_espacio) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", new String[] {"id_alquiler"});
            ps.setInt(1, a.idEspacio());
            ps.setString(2, a.proveedorId());
            ps.setInt(3, a.eventoId());
            ps.setString(4, a.negocio());
            ps.setString(5, a.contacto());
            ps.setObject(6, a.fechaIni());
            ps.setObject(7, a.fechaFin());
            ps.setString(8, a.comentarios());
            ps.setString(9, a.estado());
            ps.setDouble(10, a.precioEspacio());
            ps.setString(11, a.dimensionesEspacio());
            return ps;
        }, clave);
        return new AlquilerDB(clave.getKey().intValue(), a.idEspacio(), a.proveedorId(), a.eventoId(), a.negocio(),
                a.contacto(), a.fechaIni(), a.fechaFin(), a.comentarios(), a.estado(), a.precioEspacio(),
                a.dimensionesEspacio());
    }

    @Override
    public boolean cambiarEstado(int idAlquiler, String estado) {
        return jdbc.update("UPDATE alquileres SET estado = ? WHERE id_alquiler = ?", estado, idAlquiler) > 0;
    }
}
