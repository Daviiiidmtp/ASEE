package es.subsonic.eventos.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import es.subsonic.eventos.models.entities.EntradaDB;

/** Implementación SQL (JdbcTemplate) de EntradaDAO. */
@Repository
public class EntradaDAOSQL implements EntradaDAO {

    private static final String COLUMNAS = "id_entrada, id_festival, evento, fecha, lugar, tipo, precio, estado,"
            + " comprador_nombre, comprador_email, codigo_qr, solicitud_cancelacion";

    /** Las entradas canceladas no cuentan como vendidas. */
    private static final String VENDIDA = "estado <> 'cancelada'";

    private final JdbcTemplate jdbc;

    public EntradaDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static EntradaDB fila(ResultSet rs, int numFila) throws SQLException {
        return new EntradaDB(
                rs.getString("id_entrada"),
                rs.getInt("id_festival"),
                rs.getString("evento"),
                rs.getString("fecha"),
                rs.getString("lugar"),
                rs.getString("tipo"),
                rs.getDouble("precio"),
                rs.getString("estado"),
                rs.getString("comprador_nombre"),
                rs.getString("comprador_email"),
                rs.getString("codigo_qr"),
                rs.getBoolean("solicitud_cancelacion"));
    }

    @Override
    public List<EntradaDB> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM entradas ORDER BY id_festival, id_entrada",
                EntradaDAOSQL::fila);
    }

    @Override
    public List<EntradaDB> listarPorComprador(String email) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM entradas WHERE LOWER(comprador_email) = LOWER(?)"
                + " ORDER BY id_festival, id_entrada", EntradaDAOSQL::fila, email);
    }

    @Override
    public Optional<EntradaDB> buscar(String idEntrada) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM entradas WHERE id_entrada = ?", EntradaDAOSQL::fila,
                idEntrada).stream().findFirst();
    }

    @Override
    public Map<Integer, Integer> contarVendidasPorFestival() {
        Map<Integer, Integer> vendidas = new HashMap<>();
        jdbc.query("SELECT id_festival, COUNT(*) AS total FROM entradas WHERE " + VENDIDA + " GROUP BY id_festival",
                rs -> {
                    vendidas.put(rs.getInt("id_festival"), rs.getInt("total"));
                });
        return vendidas;
    }

    @Override
    public int contarVendidas(int idFestival) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM entradas WHERE id_festival = ? AND " + VENDIDA,
                Integer.class, idFestival);
        return total == null ? 0 : total;
    }

    @Override
    public void crear(EntradaDB e) {
        jdbc.update("INSERT INTO entradas (" + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                e.idEntrada(), e.idFestival(), e.evento(), e.fecha(), e.lugar(), e.tipo(), e.precio(), e.estado(),
                e.compradorNombre(), e.compradorEmail(), e.codigoQr(), e.solicitudCancelacion());
    }

    @Override
    public boolean actualizar(EntradaDB e) {
        return jdbc.update("UPDATE entradas SET id_festival = ?, evento = ?, fecha = ?, lugar = ?, tipo = ?,"
                + " precio = ?, estado = ?, comprador_nombre = ?, comprador_email = ?, solicitud_cancelacion = ?"
                + " WHERE id_entrada = ?",
                e.idFestival(), e.evento(), e.fecha(), e.lugar(), e.tipo(), e.precio(), e.estado(),
                e.compradorNombre(), e.compradorEmail(), e.solicitudCancelacion(), e.idEntrada()) > 0;
    }

    @Override
    public boolean eliminar(String idEntrada) {
        return jdbc.update("DELETE FROM entradas WHERE id_entrada = ?", idEntrada) > 0;
    }
}
