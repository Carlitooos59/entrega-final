package org.example.service;

import org.example.model.Turno;
import java.time.LocalDate;
import java.util.List;

public interface IServicioTurno {
    Turno crear(Turno t);
    Turno buscar(Long id);
    List<Turno> listar();
    List<Turno> buscarPorRangoFechas(LocalDate desde, LocalDate hasta);
    List<Turno> filtrarPorOdontologo(Long odontologoId);
    List<Turno> filtrarPorPaciente(Long pacienteId);
    Turno actualizar(Turno t);
    void eliminar(Long id);
}
