package org.example.dao.jdbc;

import org.example.dao.DataAccessException;
import org.example.dao.EquipoDao;
import org.example.models.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EquipoJdbcDao implements EquipoDao {

    private static final String INSERT_SQL = "INSERT INTO equipo (nombre) VALUES (?)";
    private static final String SELECT_BY_ID_SQL = "SELECT id, nombre FROM equipo WHERE id = ?";
    private static final String SELECT_ALL_SQL = "SELECT id, nombre FROM equipo";
    private static final String DELETE_BY_ID_SQL = "DELETE FROM equipo WHERE id = ?";

    private final Connection connection;

    public EquipoJdbcDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "La conexión no puede ser nula");
    }

    @Override
    public Equipo save(Equipo equipo) {
        Objects.requireNonNull(equipo, "El equipo no puede ser nulo");
        if (equipo.getNombre() == null || equipo.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacío");
        }

        try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipo.getNombre());
            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new DataAccessException("No se insertó ningún registro para el equipo", null);
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    equipo.setId(keys.getLong(1));
                }
            }
            return equipo;
        } catch (SQLException e) {
            throw new DataAccessException("Error guardando equipo por JDBC", e);
        }
    }

    @Override
    public Optional<Equipo> findById(Long id) {
        Objects.requireNonNull(id, "El ID no puede ser nulo");

        try (PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando equipo con ID " + id, e);
        }
    }

    @Override
    public List<Equipo> findAll() {
        List<Equipo> equipos = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipos.add(mapRow(rs));
            }
            return equipos;
        } catch (SQLException e) {
            throw new DataAccessException("Error listando equipos", e);
        }
    }

    @Override
    public void delete(Equipo entity) {
        Objects.requireNonNull(entity, "El equipo no puede ser nulo");
        Long id = Objects.requireNonNull(entity.getId(), "El ID del equipo no puede ser nulo");

        try (PreparedStatement ps = connection.prepareStatement(DELETE_BY_ID_SQL)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error eliminando equipo con ID " + id, e);
        }
    }

    @Override
    public List<Equipo> saveAll(Iterable<Equipo> entities) {
        Objects.requireNonNull(entities, "La colección de equipos no puede ser nula");
        List<Equipo> guardados = new ArrayList<>();
        for (Equipo equipo : entities) {
            guardados.add(save(equipo));
        }
        return guardados;
    }

    private Equipo mapRow(ResultSet rs) throws SQLException {
        Equipo equipo = new Equipo();
        equipo.setId(rs.getLong("id"));
        equipo.setNombre(rs.getString("nombre"));
        return equipo;
    }
}