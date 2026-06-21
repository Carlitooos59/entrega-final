package org.example.model;

public class Endodoncista extends Odontologo {

    public Endodoncista(Long id, String nombre, String apellido, String matricula) {
        super(id, nombre, apellido, matricula);
    }

    @Override
    public String toString() {
        return "Endodoncista | " + super.toString();
    }
}
