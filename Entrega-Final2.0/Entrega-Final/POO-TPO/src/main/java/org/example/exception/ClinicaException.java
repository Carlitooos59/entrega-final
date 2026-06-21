package org.example.exception;

public class ClinicaException extends RuntimeException {

    private final String codigo;

    public ClinicaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
