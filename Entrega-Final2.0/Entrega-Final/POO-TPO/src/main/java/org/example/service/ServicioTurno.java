package org.example.service;

import org.example.exception.DatoInvalidoException;
import org.example.exception.TurnoNoEncontradoException;
import org.example.exception.TurnoYaReservadoException;
import org.example.model.Turno;
import org.example.repository.IRepositorio;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ServicioTurno implements IServicioTurno {

    private IRepositorio<Turno, Long> repositorio;

    public ServicioTurno(IRepositorio<Turno, Long> repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public Turno crear(Turno t) {
        validar(t);
        validarDisponibilidad(t);
        return repositorio.guardar(t);
    }

    @Override
    public Turno buscar(Long id) {
        validarId(id);
        Turno turno = repositorio.buscarPorId(id);
        if (turno == null) {
            throw new TurnoNoEncontradoException(id);
        }
        return turno;
    }

    @Override
    public List<Turno> listar() {
        return repositorio.buscarTodos();
    }

    @Override
    public List<Turno> buscarPorRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new DatoInvalidoException("El rango de fechas debe tener inicio y fin validos.");
        }
        return repositorio.buscarTodos().stream()
                .filter(t -> !t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    @Override
    public List<Turno> filtrarPorOdontologo(Long odontologoId) {
        validarId(odontologoId);
        return repositorio.buscarTodos().stream()
                .filter(t -> t.getOdontologo() != null)
                .filter(t -> Objects.equals(t.getOdontologo().getId(), odontologoId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Turno> filtrarPorPaciente(Long pacienteId) {
        validarId(pacienteId);
        return repositorio.buscarTodos().stream()
                .filter(t -> t.getPaciente() != null)
                .filter(t -> Objects.equals(t.getPaciente().getId(), pacienteId))
                .collect(Collectors.toList());
    }

    @Override
    public Turno actualizar(Turno t) {
        validar(t);
        if (t.getId() == null || repositorio.buscarPorId(t.getId()) == null) {
            throw new TurnoNoEncontradoException(t.getId());
        }
        validarDisponibilidad(t);
        return repositorio.guardar(t);
    }

    @Override
    public void eliminar(Long id) {
        buscar(id);
        repositorio.eliminar(id);
    }

    private void validar(Turno t) {
        if (t == null) {
            throw new DatoInvalidoException("El turno no puede ser nulo.");
        }
        if (t.getPaciente() == null) {
            throw new DatoInvalidoException("El turno debe tener un paciente.");
        }
        if (t.getOdontologo() == null) {
            throw new DatoInvalidoException("El turno debe tener un odontologo.");
        }
        if (t.getFecha() == null || t.getHora() == null) {
            throw new DatoInvalidoException("El turno debe tener fecha y hora.");
        }
    }

    private void validarDisponibilidad(Turno turnoNuevo) {
        boolean ocupado = repositorio.buscarTodos().stream()
                .filter(t -> !Objects.equals(t.getId(), turnoNuevo.getId()))
                .filter(t -> t.getOdontologo() != null)
                .anyMatch(t -> Objects.equals(t.getOdontologo().getId(), turnoNuevo.getOdontologo().getId())
                        && Objects.equals(t.getFecha(), turnoNuevo.getFecha())
                        && Objects.equals(t.getHora(), turnoNuevo.getHora()));

        if (ocupado) {
            throw new TurnoYaReservadoException(
                    turnoNuevo.getOdontologo().getId(),
                    turnoNuevo.getFecha(),
                    turnoNuevo.getHora());
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new DatoInvalidoException("El ID debe ser mayor a cero.");
        }
    }
}
