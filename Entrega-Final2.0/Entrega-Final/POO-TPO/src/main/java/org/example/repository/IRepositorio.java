package org.example.repository;

import java.util.List;

public interface IRepositorio<T, ID> {
    T guardar(T t);
    T buscarPorId(ID id);
    List<T> buscarTodos();
    void eliminar(ID id);
}
