package org.example.service;

import org.example.model.Paciente;
import java.util.List;

public interface IServicioPaciente {
    Paciente crear(Paciente p);
    Paciente buscar(Long id);
    List<Paciente> listar();
    List<Paciente> listarOrdenadosPorApellido();
    Paciente actualizar(Paciente p);
    void eliminar(Long id);
}
