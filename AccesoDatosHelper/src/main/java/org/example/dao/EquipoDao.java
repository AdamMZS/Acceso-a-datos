package org.example.dao;

import org.example.models.Equipo;

public interface EquipoDao extends CrudDao<Equipo, Long> {
    // Aquí puedes añadir consultas específicas del dominio, por ejemplo:
    // Optional<Equipo> findByNombre(String nombre);
}