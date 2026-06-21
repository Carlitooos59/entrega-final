package org.example.repository;

import org.example.io.DatosRepositorio;
import org.example.io.PersistenciaDatos;
import org.example.model.Paciente;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepositorioPaciente implements IRepositorio<Paciente, Long> {

    private static final String RUTA_ARCHIVO = "data/pacientes.dat";

    private Map<Long, Paciente> pacientes = new HashMap<>();
    private long ultimoId = 0;
    private final PersistenciaDatos persistencia = new PersistenciaDatos();

    public RepositorioPaciente() {
        DatosRepositorio<Paciente> datos = persistencia.cargar(RUTA_ARCHIVO);
        pacientes = datos.getDatos();
        ultimoId = datos.getUltimoId();
    }

    @Override
    public Paciente guardar(Paciente p) {
        if (p.getId() == null) {
            p.setId(++ultimoId);
        }
        pacientes.put(p.getId(), p);
        persistir();
        return p;
    }

    @Override
    public Paciente buscarPorId(Long id) {
        return pacientes.get(id);
    }

    @Override
    public List<Paciente> buscarTodos() {
        return new ArrayList<>(pacientes.values());
    }

    @Override
    public void eliminar(Long id) {
        pacientes.remove(id);
        persistir();
    }

    private void persistir() {
        DatosRepositorio<Paciente> datos = new DatosRepositorio<>();
        datos.getDatos().putAll(pacientes);
        datos.setUltimoId(ultimoId);
        persistencia.guardar(RUTA_ARCHIVO, datos);
    }
}
