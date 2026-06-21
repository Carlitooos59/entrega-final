package org.example.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class TurnoControl extends Turno {

    public TurnoControl(Long id, Paciente paciente, Odontologo odontologo,
                        LocalDate fecha, LocalTime hora) {
        super(id, paciente, odontologo, fecha, hora);
    }

    @Override
    public String toString() {
        return super.toString() + " [CONTROL]";
    }
}
