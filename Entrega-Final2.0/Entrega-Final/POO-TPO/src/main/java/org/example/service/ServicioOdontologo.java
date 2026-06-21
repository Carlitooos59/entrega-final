package org.example.service;

import org.example.exception.DatoInvalidoException;
import org.example.exception.OdontologoNoEncontradoException;
import org.example.model.Odontologo;
import org.example.repository.IRepositorio;

import java.util.List;

public class ServicioOdontologo implements IServicioOdontologo {

    private IRepositorio<Odontologo, Long> repositorio;

    public ServicioOdontologo(IRepositorio<Odontologo, Long> repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Odontologo crear(Odontologo o) {
        validar(o);
        return repositorio.guardar(o);
    }

    @Override
    public Odontologo buscar(Long id) {
        validarId(id);
        Odontologo odontologo = repositorio.buscarPorId(id);
        if (odontologo == null) {
            throw new OdontologoNoEncontradoException(id);
        }
        return odontologo;
    }

    @Override
    public List<Odontologo> listar() {
        return repositorio.buscarTodos();
    }

    @Override
    public Odontologo actualizar(Odontologo o) {
        validar(o);
        if (o.getId() == null || repositorio.buscarPorId(o.getId()) == null) {
            throw new OdontologoNoEncontradoException(o.getId());
        }
        return repositorio.guardar(o);
    }

    @Override
    public void eliminar(Long id) {
        buscar(id);
        repositorio.eliminar(id);
    }

    private void validar(Odontologo o) {
        if (o == null) {
            throw new DatoInvalidoException("El odontologo no puede ser nulo.");
        }
        if (estaVacio(o.getNombre()) || estaVacio(o.getApellido())) {
            throw new DatoInvalidoException("Nombre y apellido del odontologo son obligatorios.");
        }
        if (estaVacio(o.getMatricula())) {
            throw new DatoInvalidoException("La matricula del odontologo es obligatoria.");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new DatoInvalidoException("El ID del odontologo debe ser mayor a cero.");
        }
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
