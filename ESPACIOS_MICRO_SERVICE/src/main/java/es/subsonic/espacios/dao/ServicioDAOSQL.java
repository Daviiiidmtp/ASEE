package es.subsonic.espacios.dao;

import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Implementación SQL (JdbcTemplate) de ServicioDAO. */
@Repository
public class ServicioDAOSQL implements ServicioDAO {

    private final JdbcTemplate jdbc;

    public ServicioDAOSQL(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<String> listarPorEspacio(int idEspacio) {
        return jdbc.queryForList("SELECT nombre FROM servicios WHERE id_espacio = ? ORDER BY id", String.class,
                idEspacio);
    }

    @Override
    public void anadir(int idEspacio, String nombre) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM servicios WHERE id_espacio = ? AND nombre = ?",
                Integer.class, idEspacio, nombre);
        if (total == null || total == 0) {
            jdbc.update("INSERT INTO servicios (id_espacio, nombre) VALUES (?, ?)", idEspacio, nombre);
        }
    }

    @Override
    public void reemplazar(int idEspacio, List<String> nombres) {
        jdbc.update("DELETE FROM servicios WHERE id_espacio = ?", idEspacio);
        for (String nombre : new LinkedHashSet<>(nombres)) {
            jdbc.update("INSERT INTO servicios (id_espacio, nombre) VALUES (?, ?)", idEspacio, nombre);
        }
    }
}
