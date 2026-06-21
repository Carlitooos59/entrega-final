package org.example.io;

import org.example.exception.PersistenciaException;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class PersistenciaDatos {

    public <T> DatosRepositorio<T> cargar(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || archivo.length() == 0) {
            return new DatosRepositorio<>();
        }

        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            @SuppressWarnings("unchecked")
            DatosRepositorio<T> datos = (DatosRepositorio<T>) entrada.readObject();
            return datos;
        } catch (EOFException e) {
            return new DatosRepositorio<>();
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("No se pudieron cargar los datos desde " + rutaArchivo + ".", e);
        }
    }

    public <T> void guardar(String rutaArchivo, DatosRepositorio<T> datos) {
        File archivo = new File(rutaArchivo);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new PersistenciaException("No se pudo crear la carpeta de datos.", null);
        }

        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(datos);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudieron guardar los datos en " + rutaArchivo + ".", e);
        }
    }
}
