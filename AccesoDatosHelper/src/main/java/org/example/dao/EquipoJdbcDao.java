package org.example.dao;

import org.example.models.Equipo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipoJdbcDao {

    private final Connection connection;

    public EquipoJdbcDao(Connection connection) {
        this.connection = connection;
    }

    public Equipo save(Equipo equipo) {
        String sql = "INSERT INTO equipo (nombre) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipo.getNombre());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    equipo.setId(keys.getLong(1));
                }
            }
            return equipo;
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando equipo por JDBC", e);
        }
    }

    public Optional<Equipo> findById(Long id) {
        String sql = "SELECT id, nombre FROM equipo WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Equipo eq = new Equipo();
                    eq.setId(rs.getLong("id"));
                    eq.setNombre(rs.getString("nombre"));
                    return Optional.of(eq);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando equipo por ID", e);
        }
    }

    public List<Equipo> findAll() {
        String sql = "SELECT id, nombre FROM equipo";
        List<Equipo> lista = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Equipo eq = new Equipo();
                eq.setId(rs.getLong("id"));
                eq.setNombre(rs.getString("nombre"));
                lista.add(eq);
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Error listando equipos", e);
        }
    }

    public void delete(Equipo entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("El equipo o su ID no pueden ser nulos");
        }
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando equipo", e);
        }
    }

    public void saveAll(List<Equipo> entities) {
        for (Equipo e : entities) {
            save(e);
        }
    }
}