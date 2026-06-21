package org.example.exception;

public class TurnoNoEncontradoException extends ClinicaException {

    public TurnoNoEncontradoException(Long id) {
        super("TURNO_NO_ENCONTRADO", "No existe un turno con ID " + id + ".");
    }
}
