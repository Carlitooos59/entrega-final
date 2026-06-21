package org.example.model;

public enum EstadoTurno {
    PENDIENTE,
    CONFIRMADO,
    CANCELADO,
    COMPLETADO;

    @Override
    public String toString() {
        return switch (this) {
            case PENDIENTE   -> "Pendiente";
            case CONFIRMADO  -> "Confirmado";
            case CANCELADO   -> "Cancelado";
            case COMPLETADO  -> "Completado";
        };
    }
}
