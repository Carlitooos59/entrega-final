package org.example.exception;

public class OdontologoNoEncontradoException extends ClinicaException {

    public OdontologoNoEncontradoException(Long id) {
        super("ODONTOLOGO_NO_ENCONTRADO", "No existe un odontologo con ID " + id + ".");
    }
}
