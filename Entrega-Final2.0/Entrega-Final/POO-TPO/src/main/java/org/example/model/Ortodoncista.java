package org.example.model;

public class Ortodoncista extends Odontologo {

    public Ortodoncista(Long id, String nombre, String apellido, String matricula) {
        super(id, nombre, apellido, matricula);
    }

    @Override
    public String toString() {
        return "Ortodoncista | " + super.toString();
    }
}
