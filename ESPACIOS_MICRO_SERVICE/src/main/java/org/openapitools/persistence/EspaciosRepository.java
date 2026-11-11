package org.openapitools.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.openapitools.jackson.nullable.JsonNullable;
import org.openapitools.model.AlquilerRequest;
import org.openapitools.model.AlquilerResponse;
import org.openapitools.model.Espacio;
import org.openapitools.model.EspacioRequest;
import org.openapitools.model.ResumenEspacio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

@Repository
public class EspaciosRepository {

    private static final String SCHEMA = """
            PRAGMA foreign_keys = ON;
            CREATE TABLE IF NOT EXISTS espacios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tipo TEXT NOT NULL,
                tamano TEXT,
                ubicacion TEXT,
                dimensiones TEXT,
                precio REAL NOT NULL CHECK (precio >= 0),
                capacidad_maxima INTEGER NOT NULL CHECK (capacidad_maxima > 0),
                disponibilidad INTEGER NOT NULL,
                id_festival INTEGER NOT NULL CHECK (id_festival > 0),
                descripcion TEXT
            );
            CREATE TABLE IF NOT EXISTS servicios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_espacio INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                FOREIGN KEY (id_espacio) REFERENCES espacios(id) ON DELETE CASCADE,
                UNIQUE (id_espacio, nombre)
            );
            CREATE TABLE IF NOT EXISTS alquileres (
                id_alquiler INTEGER PRIMARY KEY AUTOINCREMENT,
                id_espacio INTEGER NOT NULL,
                proveedor_id TEXT NOT NULL,
                evento_id INTEGER NOT NULL CHECK (evento_id > 0),
                negocio TEXT,
                contacto TEXT,
                fecha_ini TEXT NOT NULL,
                fecha_fin TEXT NOT NULL,
                comentarios TEXT,
                estado TEXT NOT NULL CHECK (
                    estado IN ('pendiente', 'confirmado', 'cancelado', 'finalizado')
                ),
                precio_espacio REAL NOT NULL,
                dimensiones_espacio TEXT,
                FOREIGN KEY (id_espacio) REFERENCES espacios(id) ON DELETE CASCADE
            );
            CREATE INDEX IF NOT EXISTS idx_alquileres_espacio
                ON alquileres(id_espacio);
            CREATE INDEX IF NOT EXISTS idx_alquileres_proveedor
                ON alquileres(proveedor_id);
            """;

    private final Path databasePath;

    @Autowired
    public EspaciosRepository(@Value("${espacios.database.path:espacios.db}") String databasePath) {
        this(Path.of(databasePath));
    }

    public EspaciosRepository(Path databasePath) {
        this.databasePath = databasePath.toAbsolutePath();
        try {
            Path parent = this.databasePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Connection connection = openConnection();
                 Statement statement = connection.createStatement()) {
                for (String sql : SCHEMA.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
        } catch (SQLException | IOException exception) {
            throw new IllegalStateException("No se pudo inicializar la base de datos de Espacios", exception);
        }
    }

    public List<Espacio> findEspacios(
            String tipo, String tamaño, String ubicacion, Float precioMin, Float precioMax,
            Integer idFestival, Boolean disponibilidad) {
        StringBuilder sql = new StringBuilder("SELECT * FROM espacios WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();
        addTextFilter(sql, parameters, "tipo", tipo);
        addTextFilter(sql, parameters, "tamano", tamaño);
        addTextFilter(sql, parameters, "ubicacion", ubicacion);
        if (precioMin != null) {
            sql.append(" AND precio >= ?");
            parameters.add(precioMin);
        }
        if (precioMax != null) {
            sql.append(" AND precio <= ?");
            parameters.add(precioMax);
        }
        if (idFestival != null) {
            sql.append(" AND id_festival = ?");
            parameters.add(idFestival);
        }
        if (disponibilidad != null) {
            sql.append(" AND disponibilidad = ?");
            parameters.add(disponibilidad ? 1 : 0);
        }
        sql.append(" ORDER BY id");

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, parameters);
            try (ResultSet results = statement.executeQuery()) {
                List<Espacio> espacios = new ArrayList<>();
                while (results.next()) {
                    espacios.add(mapEspacio(connection, results));
                }
                return espacios;
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public Optional<Espacio> findEspacio(Integer id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM espacios WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next()
                        ? Optional.of(mapEspacio(connection, results))
                        : Optional.empty();
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    /** Crea el espacio y devuelve el id que le asigna la base de datos (vacío si no se puede crear). */
    public Optional<Integer> createEspacio(EspacioRequest espacio) {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO espacios
                        (tipo, tamano, ubicacion, dimensiones, precio,
                         capacidad_maxima, disponibilidad, id_festival, descripcion)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """)) {
                bindEspacioFields(statement, espacio, 1);
                statement.executeUpdate();
                int id = ultimoIdInsertado(connection);
                replaceServicios(connection, id, espacio.getServicios());
                connection.commit();
                return Optional.of(id);
            } catch (SQLException exception) {
                connection.rollback();
                if (isConstraintViolation(exception)) {
                    return Optional.empty();
                }
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public boolean updateEspacio(Integer id, EspacioRequest espacio) {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE espacios
                    SET tipo = ?, tamano = ?, ubicacion = ?, dimensiones = ?, precio = ?,
                        capacidad_maxima = ?, disponibilidad = ?, id_festival = ?, descripcion = ?
                    WHERE id = ?
                    """)) {
                bindEspacioFields(statement, espacio, 1);
                statement.setInt(10, id);
                if (statement.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
                }
                replaceServicios(connection, id, espacio.getServicios());
                connection.commit();
                return true;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public boolean deleteEspacio(Integer id) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM espacios WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public Optional<String> addServicio(Integer idEspacio, String servicio) {
        try (Connection connection = openConnection()) {
            if (!exists(connection, "espacios", "id", idEspacio)) {
                return Optional.empty();
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT OR IGNORE INTO servicios (id_espacio, nombre) VALUES (?, ?)")) {
                statement.setInt(1, idEspacio);
                statement.setString(2, servicio);
                statement.executeUpdate();
                return Optional.of(servicio);
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public Optional<List<String>> findServicios(Integer idEspacio) {
        try (Connection connection = openConnection()) {
            if (!exists(connection, "espacios", "id", idEspacio)) {
                return Optional.empty();
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT nombre FROM servicios WHERE id_espacio = ? ORDER BY id")) {
                statement.setInt(1, idEspacio);
                try (ResultSet results = statement.executeQuery()) {
                    List<String> servicios = new ArrayList<>();
                    while (results.next()) {
                        servicios.add(results.getString("nombre"));
                    }
                    return Optional.of(servicios);
                }
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public Optional<AlquilerResponse> createAlquiler(Integer idEspacio, AlquilerRequest alquiler) {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Espacio espacio = findEspacio(connection, idEspacio);
                if (espacio == null || !Boolean.TRUE.equals(espacio.getDisponibilidad())
                        || hasOverlappingAlquiler(connection, idEspacio,
                                alquiler.getFechaIni(), alquiler.getFechaFin())) {
                    connection.rollback();
                    return Optional.empty();
                }
                String comentarios = nullableValue(alquiler.getComentarios());
                int idAlquiler;
                try (PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO alquileres
                            (id_espacio, proveedor_id, evento_id, negocio, contacto,
                             fecha_ini, fecha_fin, comentarios, estado,
                             precio_espacio, dimensiones_espacio)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pendiente', ?, ?)
                        """)) {
                    statement.setInt(1, idEspacio);
                    statement.setString(2, alquiler.getProveedorId().trim());
                    statement.setInt(3, alquiler.getEventoId());
                    statement.setString(4, alquiler.getNegocio());
                    statement.setString(5, alquiler.getContacto());
                    statement.setString(6, alquiler.getFechaIni().toString());
                    statement.setString(7, alquiler.getFechaFin().toString());
                    statement.setString(8, comentarios);
                    statement.setFloat(9, espacio.getPrecio());
                    statement.setString(10, espacio.getDimensiones());
                    statement.executeUpdate();
                    idAlquiler = ultimoIdInsertado(connection);
                }
                connection.commit();
                return findAlquiler(connection, idAlquiler);
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public Optional<AlquilerResponse> findAlquiler(Integer idAlquiler) {
        try (Connection connection = openConnection()) {
            return findAlquiler(connection, idAlquiler);
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    public List<AlquilerResponse> findAlquileresPorEspacio(Integer idEspacio) {
        return findAlquileres("id_espacio", idEspacio);
    }

    public List<AlquilerResponse> findAlquileresPorProveedor(String idProveedor) {
        return findAlquileres("proveedor_id", idProveedor);
    }

    public Optional<AlquilerResponse> updateEstadoAlquiler(
            Integer idAlquiler, AlquilerResponse.EstadoEnum estado) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE alquileres SET estado = ? WHERE id_alquiler = ?")) {
            statement.setString(1, estado.getValue());
            statement.setInt(2, idAlquiler);
            if (statement.executeUpdate() == 0) {
                return Optional.empty();
            }
            return findAlquiler(connection, idAlquiler);
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    private List<AlquilerResponse> findAlquileres(String column, Object value) {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM alquileres WHERE " + column + " = ? ORDER BY id_alquiler")) {
            statement.setObject(1, value);
            try (ResultSet results = statement.executeQuery()) {
                List<AlquilerResponse> alquileres = new ArrayList<>();
                while (results.next()) {
                    alquileres.add(mapAlquiler(results));
                }
                return alquileres;
            }
        } catch (SQLException exception) {
            throw databaseFailure(exception);
        }
    }

    private Optional<AlquilerResponse> findAlquiler(Connection connection, Integer idAlquiler)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM alquileres WHERE id_alquiler = ?")) {
            statement.setInt(1, idAlquiler);
            try (ResultSet results = statement.executeQuery()) {
                return results.next()
                        ? Optional.of(mapAlquiler(results))
                        : Optional.empty();
            }
        }
    }

    private boolean hasOverlappingAlquiler(
            Connection connection, Integer idEspacio,
            OffsetDateTime fechaIni, OffsetDateTime fechaFin) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT fecha_ini, fecha_fin FROM alquileres
                WHERE id_espacio = ? AND estado IN ('pendiente', 'confirmado')
                """)) {
            statement.setInt(1, idEspacio);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    OffsetDateTime existingStart = OffsetDateTime.parse(results.getString("fecha_ini"));
                    OffsetDateTime existingEnd = OffsetDateTime.parse(results.getString("fecha_fin"));
                    if (fechaIni.isBefore(existingEnd) && fechaFin.isAfter(existingStart)) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    private Espacio findEspacio(Connection connection, Integer id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM espacios WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? mapEspacio(connection, results) : null;
            }
        }
    }

    private Espacio mapEspacio(Connection connection, ResultSet result) throws SQLException {
        Espacio espacio = new Espacio(
                result.getInt("id"),
                result.getString("tipo"),
                result.getFloat("precio"),
                result.getInt("capacidad_maxima"),
                result.getInt("disponibilidad") != 0,
                result.getInt("id_festival"));
        espacio.setTamaño(result.getString("tamano"));
        espacio.setUbicacion(result.getString("ubicacion"));
        espacio.setDimensiones(result.getString("dimensiones"));
        String descripcion = result.getString("descripcion");
        espacio.setDescripcion(JsonNullable.of(descripcion));
        espacio.setServicios(findServicios(connection, espacio.getId()));
        return espacio;
    }

    private AlquilerResponse mapAlquiler(ResultSet result) throws SQLException {
        ResumenEspacio resumen = new ResumenEspacio(
                result.getFloat("precio_espacio"),
                result.getString("dimensiones_espacio"));
        AlquilerResponse alquiler = new AlquilerResponse(
                result.getInt("id_alquiler"),
                result.getString("proveedor_id"),
                result.getInt("evento_id"),
                OffsetDateTime.parse(result.getString("fecha_ini")),
                OffsetDateTime.parse(result.getString("fecha_fin")),
                AlquilerResponse.EstadoEnum.fromValue(result.getString("estado")),
                resumen);
        alquiler.setNegocio(result.getString("negocio"));
        alquiler.setContacto(result.getString("contacto"));
        alquiler.setComentarios(JsonNullable.of(result.getString("comentarios")));
        return alquiler;
    }

    private void bindEspacioFields(
            PreparedStatement statement, EspacioRequest espacio, int firstIndex) throws SQLException {
        statement.setString(firstIndex, espacio.getTipo().trim());
        statement.setString(firstIndex + 1, espacio.getTamaño());
        statement.setString(firstIndex + 2, espacio.getUbicacion());
        statement.setString(firstIndex + 3, espacio.getDimensiones());
        statement.setFloat(firstIndex + 4, espacio.getPrecio());
        statement.setInt(firstIndex + 5, espacio.getCapacidadMaxima());
        statement.setInt(firstIndex + 6, Boolean.TRUE.equals(espacio.getDisponibilidad()) ? 1 : 0);
        statement.setInt(firstIndex + 7, espacio.getIdFestival());
        statement.setString(firstIndex + 8, nullableValue(espacio.getDescripcion()));
    }

    private void replaceServicios(Connection connection, Integer id, List<String> servicios)
            throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM servicios WHERE id_espacio = ?")) {
            delete.setInt(1, id);
            delete.executeUpdate();
        }
        if (servicios == null) {
            return;
        }
        Set<String> uniqueServices = new LinkedHashSet<>();
        for (String servicio : servicios) {
            uniqueServices.add(servicio.trim());
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO servicios (id_espacio, nombre) VALUES (?, ?)")) {
            for (String servicio : uniqueServices) {
                insert.setInt(1, id);
                insert.setString(2, servicio);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    private List<String> findServicios(Connection connection, Integer id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT nombre FROM servicios WHERE id_espacio = ? ORDER BY id")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                List<String> servicios = new ArrayList<>();
                while (results.next()) {
                    servicios.add(results.getString("nombre"));
                }
                return servicios;
            }
        }
    }

    private boolean exists(Connection connection, String table, String column, Object value)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM " + table + " WHERE " + column + " = ?")) {
            statement.setObject(1, value);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    /**
     * Id autoincremental de la última fila insertada con esta conexión. El driver de
     * SQLite ya no implementa getGeneratedKeys(), así que se pide a SQLite directamente.
     */
    private static int ultimoIdInsertado(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT last_insert_rowid()")) {
            if (!result.next()) {
                throw new SQLException("La base de datos no devolvió el identificador insertado");
            }
            return result.getInt(1);
        }
    }

    private Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static void addTextFilter(
            StringBuilder sql, List<Object> parameters, String column, String value) {
        if (value != null) {
            sql.append(" AND lower(").append(column).append(") = lower(?)");
            parameters.add(value);
        }
    }

    private static void bind(PreparedStatement statement, List<Object> parameters)
            throws SQLException {
        for (int index = 0; index < parameters.size(); index++) {
            statement.setObject(index + 1, parameters.get(index));
        }
    }

    private static String nullableValue(JsonNullable<String> value) {
        return value != null && value.isPresent() ? value.get() : null;
    }

    private static boolean isConstraintViolation(SQLException exception) {
        return exception.getErrorCode() == 19;
    }

    private static IllegalStateException databaseFailure(SQLException exception) {
        return new IllegalStateException("Error al acceder a la base de datos de Espacios", exception);
    }
}
