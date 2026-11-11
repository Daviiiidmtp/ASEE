package es.subsonic.eventos.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import es.subsonic.eventos.models.entities.PaseDB;

/** Implementación SQL (JdbcTemplate) de PaseDAO. */
@Repository
public class PaseDAOSQL implements PaseDAO {

    private static final String COLUMNAS = "p.id_pase, p.nombre, p.precio";

    private final JdbcTemplate jdbc;

    public PaseDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static PaseDB fila(ResultSet rs, int numFila) throws SQLException {
        return new PaseDB(rs.getInt("id_pase"), rs.getString("nombre"), rs.getDouble("precio"));
    }

    @Override
    public List<PaseDB> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM pases p ORDER BY p.id_pase", PaseDAOSQL::fila);
    }

    @Override
    public Optional<PaseDB> buscar(int idPase) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM pases p WHERE p.id_pase = ?", PaseDAOSQL::fila, idPase)
                .stream().findFirst();
    }

    @Override
    public List<PaseDB> listarPorFestival(int idFestival) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM pases p"
                + " JOIN festival_pases fp ON fp.id_pase = p.id_pase"
                + " WHERE fp.id_festival = ? ORDER BY p.id_pase", PaseDAOSQL::fila, idFestival);
    }

    @Override
    public List<Integer> idsInexistentes(Collection<Integer> idsPases) {
        List<Integer> faltan = new ArrayList<>();
        for (Integer id : new LinkedHashSet<>(idsPases)) {
            Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM pases WHERE id_pase = ?", Integer.class, id);
            if (total == null || total == 0) {
                faltan.add(id);
            }
        }
        return faltan;
    }

    @Override
    public PaseDB crear(PaseDB pase) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO pases (nombre, precio) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, pase.nombre());
            ps.setDouble(2, pase.precio());
            return ps;
        }, clave);
        return new PaseDB(clave.getKey().intValue(), pase.nombre(), pase.precio());
    }

    @Override
    public boolean actualizar(PaseDB pase) {
        return jdbc.update("UPDATE pases SET nombre = ?, precio = ? WHERE id_pase = ?",
                pase.nombre(), pase.precio(), pase.idPase()) > 0;
    }

    @Override
    public boolean eliminar(int idPase) {
        // Las filas de festival_pases se borran solas (ON DELETE CASCADE).
        return jdbc.update("DELETE FROM pases WHERE id_pase = ?", idPase) > 0;
    }
}
