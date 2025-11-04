package com.example.meditrack.models;

public class Servicio {
    private String nombre;
    private int icono;
    private int color;

    public Servicio(String nombre, int icono, int color) {
        this.nombre = nombre;
        this.icono = icono;
        this.color = color;
    }

    public String getNombre() { return nombre; }
    public int getIcono() { return icono; }
    public int getColor() { return color; }
}
