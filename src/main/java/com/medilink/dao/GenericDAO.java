package com.medilink.dao;

import java.util.List;
import java.util.Optional;

/** Standard CRUD contract every DAO implements. */
public interface GenericDAO<T> {
    T create(T entity);              // returns the entity with its new id
    Optional<T> findById(int id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(int id);
}
