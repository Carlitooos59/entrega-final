package org.example.model;

import java.io.Serializable;

public class Domicilio implements Serializable {

    private String calle;
    private int numero;
    private String provincia;
    private String localidad;

    public Domicilio(String calle, int numero, String provincia, String localidad) {
        this.calle = calle;
        this.numero = numero;
        this.provincia = provincia;
        this.localidad = localidad;
    }

    public String getCalle() { return calle; }
    public int getNumero() { return numero; }
    public String getProvincia() { return provincia; }
    public String getLocalidad() { return localidad; }

    @Override
    public String toString() {
        return calle + " " + numero + ", " + localidad + ", " + provincia;
    }
}
