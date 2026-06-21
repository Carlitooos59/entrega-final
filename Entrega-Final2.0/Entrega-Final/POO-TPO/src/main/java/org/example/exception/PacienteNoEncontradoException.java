package org.example.exception;

public class PacienteNoEncontradoException extends ClinicaException {

    public PacienteNoEncontradoException(Long id) {
        super("PACIENTE_NO_ENCONTRADO", "No existe un paciente con ID " + id + ".");
    }
}
