package org.example.exception;

public class DatoInvalidoException extends ClinicaException {

    public DatoInvalidoException(String mensaje) {
        super("DATO_INVALIDO", mensaje);
    }
}
