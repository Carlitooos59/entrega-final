package org.example.repository;

import org.example.io.DatosRepositorio;
import org.example.io.PersistenciaDatos;
import org.example.model.Odontologo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepositorioOdontologo implements IRepositorio<Odontologo, Long> {

    private static final String RUTA_ARCHIVO = "data/odontologos.dat";

    private Map<Long, Odontologo> odontologos = new HashMap<>();
    private long ultimoId = 0;
    private final PersistenciaDatos persistencia = new PersistenciaDatos();

    public RepositorioOdontologo() {
        DatosRepositorio<Odontologo> datos = persistencia.cargar(RUTA_ARCHIVO);
        odontologos = datos.getDatos();
        ultimoId = datos.getUltimoId();
    }

    @Override
    public Odontologo guardar(Odontologo o) {
        if (o.getId() == null) {
            o.setId(++ultimoId);
        }
        odontologos.put(o.getId(), o);
        persistir();
        return o;
    }

    @Override
    public Odontologo buscarPorId(Long id) {
        return odontologos.get(id);
    }

    @Override
    public List<Odontologo> buscarTodos() {
        return new ArrayList<>(odontologos.values());
    }

    @Override
    public void eliminar(Long id) {
        odontologos.remove(id);
        persistir();
    }

    private void persistir() {
        DatosRepositorio<Odontologo> datos = new DatosRepositorio<>();
        datos.getDatos().putAll(odontologos);
        datos.setUltimoId(ultimoId);
        persistencia.guardar(RUTA_ARCHIVO, datos);
    }
}
