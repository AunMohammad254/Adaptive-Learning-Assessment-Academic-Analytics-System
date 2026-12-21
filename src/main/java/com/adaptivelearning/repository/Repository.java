package com.adaptivelearning.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence contract for all repositories.
 */
public interface Repository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
}
