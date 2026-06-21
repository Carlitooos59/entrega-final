package org.example.service;

import org.example.model.*;

import java.time.LocalDate;
import java.util.List;

public class Recepcionista {

    private final IServicioPaciente servicioPaciente;
    private final IServicioOdontologo servicioOdontologo;
    private final IServicioTurno servicioTurno;

    public Recepcionista(IServicioPaciente servicioPaciente,
                         IServicioOdontologo servicioOdontologo,
                         IServicioTurno servicioTurno) {
        this.servicioPaciente   = servicioPaciente;
        this.servicioOdontologo = servicioOdontologo;
        this.servicioTurno      = servicioTurno;
    }

    // --- Pacientes ---
    public Paciente crearPaciente(Paciente p)       { return servicioPaciente.crear(p); }
    public Paciente buscarPaciente(Long id)          { return servicioPaciente.buscar(id); }
    public List<Paciente> listarPacientes()          { return servicioPaciente.listar(); }
    public List<Paciente> listarPacientesOrdenadosPorApellido() { return servicioPaciente.listarOrdenadosPorApellido(); }
    public Paciente actualizarPaciente(Paciente p)  { return servicioPaciente.actualizar(p); }
    public void eliminarPaciente(Long id)            { servicioPaciente.eliminar(id); }

    // --- Odontologos ---
    public Odontologo crearOdontologo(Odontologo o)      { return servicioOdontologo.crear(o); }
    public Odontologo buscarOdontologo(Long id)           { return servicioOdontologo.buscar(id); }
    public List<Odontologo> listarOdontologos()           { return servicioOdontologo.listar(); }
    public Odontologo actualizarOdontologo(Odontologo o) { return servicioOdontologo.actualizar(o); }
    public void eliminarOdontologo(Long id)               { servicioOdontologo.eliminar(id); }

    // --- Turnos ---
    public Turno crearTurno(Turno t)       { return servicioTurno.crear(t); }
    public Turno buscarTurno(Long id)       { return servicioTurno.buscar(id); }
    public List<Turno> listarTurnos()       { return servicioTurno.listar(); }
    public List<Turno> buscarTurnosPorRangoFechas(LocalDate desde, LocalDate hasta) { return servicioTurno.buscarPorRangoFechas(desde, hasta); }
    public List<Turno> filtrarTurnosPorOdontologo(Long odontologoId) { return servicioTurno.filtrarPorOdontologo(odontologoId); }
    public List<Turno> filtrarTurnosPorPaciente(Long pacienteId)     { return servicioTurno.filtrarPorPaciente(pacienteId); }
    public Turno actualizarTurno(Turno t)  { return servicioTurno.actualizar(t); }
    public void eliminarTurno(Long id)      { servicioTurno.eliminar(id); }
}
