package org.example.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Paciente implements Serializable, Comparable<Paciente> {

    private Long id;
    private String nombre;
    private String apellido;
    private int dni;
    private LocalDate fechaAlta;
    private Domicilio domicilio;

    public Paciente(Long id, String nombre, String apellido, int dni, LocalDate fechaAlta, Domicilio domicilio) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.fechaAlta = fechaAlta;
        this.domicilio = domicilio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public int getDni() { return dni; }
    public void setDni(int dni) { this.dni = dni; }

    public LocalDate getFechaAlta() { return fechaAlta; }

    public Domicilio getDomicilio() { return domicilio; }
    public void setDomicilio(Domicilio domicilio) { this.domicilio = domicilio; }

    @Override
    public int compareTo(Paciente otro) {
        int porApellido = this.apellido.compareToIgnoreCase(otro.apellido);
        if (porApellido != 0) {
            return porApellido;
        }
        return this.nombre.compareToIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return "Paciente #" + id + ": " + nombre + " " + apellido +
               " | DNI: " + dni +
               " | Fecha alta: " + fechaAlta +
               " | Domicilio: " + domicilio;
    }
}
