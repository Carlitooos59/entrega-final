package org.example.exception;

public class PersistenciaException extends ClinicaException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super("ERROR_PERSISTENCIA", mensaje);
        initCause(causa);
    }
}
