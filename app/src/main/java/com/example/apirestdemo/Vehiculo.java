package com.utn.apirestdemo;

public class Vehiculo {
    public String id;
    public String marcaId;
    public String modelo;
    public int anio;
    public String color;

    public Vehiculo() {}

    public Vehiculo(String marcaId, String modelo, int anio, String color) {
        this.marcaId = marcaId;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
    }
}
