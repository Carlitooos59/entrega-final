package org.example.exception;

import java.time.LocalDate;
import java.time.LocalTime;

public class TurnoYaReservadoException extends ClinicaException {

    public TurnoYaReservadoException(Long odontologoId, LocalDate fecha, LocalTime hora) {
        super("TURNO_YA_RESERVADO",
                "El odontologo con ID " + odontologoId + " ya tiene un turno el " + fecha + " a las " + hora + ".");
    }
}
