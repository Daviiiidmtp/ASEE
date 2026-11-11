package es.subsonic.espacios.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import es.subsonic.espacios.models.entities.EspacioDB;

/** Implementación SQL (JdbcTemplate) de EspacioDAO. */
@Repository
public class EspacioDAOSQL implements EspacioDAO {

    private static final String COLUMNAS = "id, tipo, tamano, ubicacion, dimensiones, precio, capacidad_maxima,"
            + " disponibilidad, id_festival, descripcion";

    private final JdbcTemplate jdbc;

    public EspacioDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static EspacioDB fila(ResultSet rs, int numFila) throws SQLException {
        return new EspacioDB(
                rs.getInt("id"),
                rs.getString("tipo"),
                rs.getString("tamano"),
                rs.getString("ubicacion"),
                rs.getString("dimensiones"),
                rs.getDouble("precio"),
                rs.getInt("capacidad_maxima"),
                rs.getBoolean("disponibilidad"),
                rs.getInt("id_festival"),
                rs.getString("descripcion"));
    }

    @Override
    public List<EspacioDB> buscar(FiltroEspacios f) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNAS + " FROM espacios WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        filtroTexto(sql, parametros, "tipo", f.tipo());
        filtroTexto(sql, parametros, "tamano", f.tamano());
        filtroTexto(sql, parametros, "ubicacion", f.ubicacion());
        if (f.precioMin() != null) {
            sql.append(" AND precio >= ?");
            parametros.add(f.precioMin());
        }
        if (f.precioMax() != null) {
            sql.append(" AND precio <= ?");
            parametros.add(f.precioMax());
        }
        if (f.idFestival() != null) {
            sql.append(" AND id_festival = ?");
            parametros.add(f.idFestival());
        }
        if (f.disponibilidad() != null) {
            sql.append(" AND disponibilidad = ?");
            parametros.add(f.disponibilidad());
        }
        sql.append(" ORDER BY id");
        return jdbc.query(sql.toString(), EspacioDAOSQL::fila, parametros.toArray());
    }

    private static void filtroTexto(StringBuilder sql, List<Object> parametros, String columna, String valor) {
        if (valor != null) {
            sql.append(" AND LOWER(").append(columna).append(") = LOWER(?)");
            parametros.add(valor.trim());
        }
    }

    @Override
    public Optional<EspacioDB> buscar(int id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM espacios WHERE id = ?", EspacioDAOSQL::fila, id)
                .stream().findFirst();
    }

    @Override
    public boolean existe(int id) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM espacios WHERE id = ?", Integer.class, id);
        return total != null && total > 0;
    }

    @Override
    public EspacioDB crear(EspacioDB e) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement("INSERT INTO espacios (tipo, tamano, ubicacion,"
                    + " dimensiones, precio, capacidad_maxima, disponibilidad, id_festival, descripcion)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", new String[] {"id"});
            ps.setString(1, e.tipo());
            ps.setString(2, e.tamano());
            ps.setString(3, e.ubicacion());
            ps.setString(4, e.dimensiones());
            ps.setDouble(5, e.precio());
            ps.setInt(6, e.capacidadMaxima());
            ps.setBoolean(7, e.disponibilidad());
            ps.setInt(8, e.idFestival());
            ps.setString(9, e.descripcion());
            return ps;
        }, clave);
        return new EspacioDB(clave.getKey().intValue(), e.tipo(), e.tamano(), e.ubicacion(), e.dimensiones(),
                e.precio(), e.capacidadMaxima(), e.disponibilidad(), e.idFestival(), e.descripcion());
    }

    @Override
    public boolean actualizar(EspacioDB e) {
        return jdbc.update("UPDATE espacios SET tipo = ?, tamano = ?, ubicacion = ?, dimensiones = ?, precio = ?,"
                + " capacidad_maxima = ?, disponibilidad = ?, id_festival = ?, descripcion = ? WHERE id = ?",
                e.tipo(), e.tamano(), e.ubicacion(), e.dimensiones(), e.precio(), e.capacidadMaxima(),
                e.disponibilidad(), e.idFestival(), e.descripcion(), e.id()) > 0;
    }

    @Override
    public boolean eliminar(int id) {
        // Sus servicios y alquileres se borran solos (ON DELETE CASCADE).
        return jdbc.update("DELETE FROM espacios WHERE id = ?", id) > 0;
    }
}
