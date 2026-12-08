package com.sincodigos.modelo;

public enum NivelReputacion {
    AMENAZA("Amenaza"),
    NEUTRAL("Neutral"),
    AMIGABLE("Amigable");

    private final String nombre;

    NivelReputacion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
