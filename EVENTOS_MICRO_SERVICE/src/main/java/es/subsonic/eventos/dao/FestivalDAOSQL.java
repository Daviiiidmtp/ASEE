package es.subsonic.eventos.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import es.subsonic.eventos.models.entities.FestivalDB;

/**
 * Implementación SQL (JdbcTemplate) de FestivalDAO.
 *
 * Las fechas se guardan en UTC (DATETIME sin zona) y se devuelven con desfase Z.
 */
@Repository
public class FestivalDAOSQL implements FestivalDAO {

    private static final String COLUMNAS = "id_festival, nombre_evento, fecha_inicio, fecha_fin, ubicacion,"
            + " espacios_utilizados, descripcion, url_imagen";

    private final JdbcTemplate jdbc;

    public FestivalDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ------------------------------------------------------------ fechas

    private static LocalDateTime aUtc(OffsetDateTime fecha) {
        return fecha.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    private static OffsetDateTime deUtc(ResultSet rs, String columna) throws SQLException {
        LocalDateTime valor = rs.getObject(columna, LocalDateTime.class);
        return valor == null ? null : valor.atOffset(ZoneOffset.UTC);
    }

    // ------------------------------------------------------------ lectura

    private FestivalDB fila(ResultSet rs, int numFila) throws SQLException {
        return new FestivalDB(
                rs.getInt("id_festival"),
                rs.getString("nombre_evento"),
                deUtc(rs, "fecha_inicio"),
                deUtc(rs, "fecha_fin"),
                rs.getString("ubicacion"),
                rs.getString("espacios_utilizados"),
                rs.getString("descripcion"),
                rs.getString("url_imagen"),
                List.of(),
                List.of());
    }

    /** Añade patrocinadores e ids de pases a un festival leído de la tabla. */
    private FestivalDB completar(FestivalDB f) {
        List<String> patrocinadores = jdbc.queryForList(
                "SELECT nombre FROM festival_patrocinadores WHERE id_festival = ? ORDER BY posicion",
                String.class, f.idFestival());
        List<Integer> idsPases = jdbc.queryForList(
                "SELECT id_pase FROM festival_pases WHERE id_festival = ? ORDER BY id_pase",
                Integer.class, f.idFestival());
        return new FestivalDB(f.idFestival(), f.nombreEvento(), f.fechaInicio(), f.fechaFin(), f.ubicacion(),
                f.espaciosUtilizados(), f.descripcion(), f.urlImagen(), patrocinadores, idsPases);
    }

    @Override
    public List<FestivalDB> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM festivales ORDER BY fecha_inicio, id_festival", this::fila)
                .stream().map(this::completar).toList();
    }

    @Override
    public Optional<FestivalDB> buscar(int idFestival) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM festivales WHERE id_festival = ?", this::fila, idFestival)
                .stream().findFirst().map(this::completar);
    }

    @Override
    public boolean existe(int idFestival) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM festivales WHERE id_festival = ?", Integer.class, idFestival);
        return total != null && total > 0;
    }

    @Override
    public List<FestivalDB> buscarPorFiltros(String texto, OffsetDateTime desde, OffsetDateTime hasta,
            String ubicacion) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNAS + " FROM festivales WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null) {
            sql.append(" AND (LOWER(nombre_evento) LIKE ? OR LOWER(COALESCE(descripcion, '')) LIKE ?"
                    + " OR LOWER(ubicacion) LIKE ?)");
            String patron = contiene(texto);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        if (desde != null) {
            sql.append(" AND fecha_fin >= ?");
            parametros.add(aUtc(desde));
        }
        if (hasta != null) {
            sql.append(" AND fecha_inicio <= ?");
            parametros.add(aUtc(hasta));
        }
        if (ubicacion != null) {
            sql.append(" AND LOWER(ubicacion) LIKE ?");
            parametros.add(contiene(ubicacion));
        }
        sql.append(" ORDER BY fecha_inicio, id_festival");
        return jdbc.query(sql.toString(), this::fila, parametros.toArray())
                .stream().map(this::completar).toList();
    }

    private static String contiene(String texto) {
        return "%" + texto.toLowerCase(Locale.ROOT) + "%";
    }

    // ------------------------------------------------------------ escritura

    @Override
    @Transactional
    public FestivalDB crear(FestivalDB festival) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO festivales (nombre_evento, fecha_inicio, fecha_fin, ubicacion,"
                            + " espacios_utilizados, descripcion, url_imagen) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, festival.nombreEvento());
            ps.setObject(2, aUtc(festival.fechaInicio()));
            ps.setObject(3, aUtc(festival.fechaFin()));
            ps.setString(4, festival.ubicacion());
            ps.setString(5, festival.espaciosUtilizados());
            ps.setString(6, festival.descripcion());
            ps.setString(7, festival.urlImagen());
            return ps;
        }, clave);
        int id = clave.getKey().intValue();
        guardarRelaciones(id, festival);
        return buscar(id).orElseThrow();
    }

    @Override
    @Transactional
    public boolean actualizar(FestivalDB festival) {
        int filas = jdbc.update("UPDATE festivales SET nombre_evento = ?, fecha_inicio = ?, fecha_fin = ?,"
                + " ubicacion = ?, espacios_utilizados = ?, descripcion = ?, url_imagen = ? WHERE id_festival = ?",
                festival.nombreEvento(), aUtc(festival.fechaInicio()), aUtc(festival.fechaFin()),
                festival.ubicacion(), festival.espaciosUtilizados(), festival.descripcion(), festival.urlImagen(),
                festival.idFestival());
        if (filas == 0) {
            return false;
        }
        jdbc.update("DELETE FROM festival_patrocinadores WHERE id_festival = ?", festival.idFestival());
        jdbc.update("DELETE FROM festival_pases WHERE id_festival = ?", festival.idFestival());
        guardarRelaciones(festival.idFestival(), festival);
        return true;
    }

    private void guardarRelaciones(int idFestival, FestivalDB festival) {
        List<String> patrocinadores = festival.patrocinadores() == null ? List.of() : festival.patrocinadores();
        for (int i = 0; i < patrocinadores.size(); i++) {
            jdbc.update("INSERT INTO festival_patrocinadores (id_festival, posicion, nombre) VALUES (?, ?, ?)",
                    idFestival, i, patrocinadores.get(i));
        }
        List<Integer> idsPases = festival.idsPases() == null ? List.of() : festival.idsPases();
        for (Integer idPase : new LinkedHashSet<>(idsPases)) {
            jdbc.update("INSERT INTO festival_pases (id_festival, id_pase) VALUES (?, ?)", idFestival, idPase);
        }
    }

    @Override
    @Transactional
    public boolean eliminar(int idFestival) {
        // festival_pases y festival_patrocinadores se borran solas (ON DELETE CASCADE).
        return jdbc.update("DELETE FROM festivales WHERE id_festival = ?", idFestival) > 0;
    }
}
