package org.example.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class TurnoUrgente extends Turno {

    private int prioridad; // valor del 1 al 5

    public TurnoUrgente(Long id, Paciente paciente, Odontologo odontologo,
                        LocalDate fecha, LocalTime hora, int prioridad) {
        super(id, paciente, odontologo, fecha, hora);
        this.prioridad = prioridad;
    }

    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }

    @Override
    public String toString() {
        return super.toString() + " | Prioridad: " + prioridad + " [URGENTE]";
    }
}
