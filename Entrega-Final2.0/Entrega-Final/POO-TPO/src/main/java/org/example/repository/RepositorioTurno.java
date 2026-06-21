package org.example.repository;

import org.example.io.DatosRepositorio;
import org.example.io.PersistenciaDatos;
import org.example.model.Turno;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepositorioTurno implements IRepositorio<Turno, Long> {

    private static final String RUTA_ARCHIVO = "data/turnos.dat";

    private Map<Long, Turno> turnos = new HashMap<>();
    private long ultimoId = 0;
    private final PersistenciaDatos persistencia = new PersistenciaDatos();

    public RepositorioTurno() {
        DatosRepositorio<Turno> datos = persistencia.cargar(RUTA_ARCHIVO);
        turnos = datos.getDatos();
        ultimoId = datos.getUltimoId();
    }

    @Override
    public Turno guardar(Turno t) {
        if (t.getId() == null) {
            t.setId(++ultimoId);
        }
        turnos.put(t.getId(), t);
        persistir();
        return t;
    }

    @Override
    public Turno buscarPorId(Long id) {
        return turnos.get(id);
    }

    @Override
    public List<Turno> buscarTodos() {
        return new ArrayList<>(turnos.values());
    }

    @Override
    public void eliminar(Long id) {
        turnos.remove(id);
        persistir();
    }

    private void persistir() {
        DatosRepositorio<Turno> datos = new DatosRepositorio<>();
        datos.getDatos().putAll(turnos);
        datos.setUltimoId(ultimoId);
        persistencia.guardar(RUTA_ARCHIVO, datos);
    }
}
