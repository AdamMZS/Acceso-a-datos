package org.example.repositories;


import java.util.List;
import java.util.Optional;

public interface GenericoRepository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void saveAll(List<T> entities);
}
