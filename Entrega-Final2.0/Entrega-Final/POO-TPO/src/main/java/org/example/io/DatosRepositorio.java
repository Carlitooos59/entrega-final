package org.example.io;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class DatosRepositorio<T> implements Serializable {

    private long ultimoId;
    private Map<Long, T> datos = new HashMap<>();

    public long getUltimoId() {
        return ultimoId;
    }

    public void setUltimoId(long ultimoId) {
        this.ultimoId = ultimoId;
    }

    public Map<Long, T> getDatos() {
        return datos;
    }
}
