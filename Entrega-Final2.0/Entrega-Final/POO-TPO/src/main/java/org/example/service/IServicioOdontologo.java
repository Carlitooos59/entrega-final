package org.example.service;

import org.example.model.Odontologo;
import java.util.List;

public interface IServicioOdontologo {
    Odontologo crear(Odontologo o);
    Odontologo buscar(Long id);
    List<Odontologo> listar();
    Odontologo actualizar(Odontologo o);
    void eliminar(Long id);
}
