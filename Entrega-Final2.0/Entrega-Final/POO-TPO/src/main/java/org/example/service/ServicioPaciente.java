package org.example.service;

import org.example.exception.DatoInvalidoException;
import org.example.exception.PacienteNoEncontradoException;
import org.example.model.Paciente;
import org.example.repository.IRepositorio;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ServicioPaciente implements IServicioPaciente {

    private IRepositorio<Paciente, Long> repositorio;

    public ServicioPaciente(IRepositorio<Paciente, Long> repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Paciente crear(Paciente p) {
        validar(p);
        return repositorio.guardar(p);
    }

    @Override
    public Paciente buscar(Long id) {
        validarId(id, "El ID del paciente debe ser mayor a cero.");
        Paciente paciente = repositorio.buscarPorId(id);
        if (paciente == null) {
            throw new PacienteNoEncontradoException(id);
        }
        return paciente;
    }

    @Override
    public List<Paciente> listar() {
        return repositorio.buscarTodos();
    }

    @Override
    public List<Paciente> listarOrdenadosPorApellido() {
        return repositorio.buscarTodos().stream()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }

    @Override
    public Paciente actualizar(Paciente p) {
        validar(p);
        if (p.getId() == null || repositorio.buscarPorId(p.getId()) == null) {
            throw new PacienteNoEncontradoException(p.getId());
        }
        return repositorio.guardar(p);
    }

    @Override
    public void eliminar(Long id) {
        buscar(id);
        repositorio.eliminar(id);
    }

    private void validar(Paciente p) {
        if (p == null) {
            throw new DatoInvalidoException("El paciente no puede ser nulo.");
        }
        if (estaVacio(p.getNombre()) || estaVacio(p.getApellido())) {
            throw new DatoInvalidoException("Nombre y apellido del paciente son obligatorios.");
        }
        if (p.getDni() <= 0) {
            throw new DatoInvalidoException("El DNI del paciente debe ser mayor a cero.");
        }
        if (p.getDomicilio() == null) {
            throw new DatoInvalidoException("El domicilio del paciente es obligatorio.");
        }
    }

    private void validarId(Long id, String mensaje) {
        if (id == null || id <= 0) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
