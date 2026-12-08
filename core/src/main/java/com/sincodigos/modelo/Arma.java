package com.sincodigos.modelo;

// Las armas del juego. PUNIO es la que se usa cuando no hay ninguna casilla elegida.
// Cada una cambia cuánto daño hace, cada cuánto se puede atacar y si dispara.
public enum Arma {
    //          nombre     daño, alcance, segundos entre ataques, ¿dispara?
    PUNIO(      "Puño",    1,    44f,     0.4f,                  false),
    CUCHILLO(   "Cuchillo", 2,   44f,     0.3f,                  false),
    MACHETE(    "Machete", 3,    52f,     0.7f,                  false),
    PISTOLA_22( "Calibre 22",   1,    0f,      0.2f,                  true),
    PISTOLA_9MM("9 mm",         2,    0f,      0.45f,                 true),
    MAGNUM_357( "Revólver",     3,    0f,      0.9f,                  true);

    private final String nombre;
    private final int danio;
    private final float alcance;
    private final float enfriamiento;
    private final boolean deFuego;

    Arma(String nombre, int danio, float alcance, float enfriamiento, boolean deFuego) {
        this.nombre = nombre;
        this.danio = danio;
        this.alcance = alcance;
        this.enfriamiento = enfriamiento;
        this.deFuego = deFuego;
    }

    public String getNombre() {
        return nombre;
    }

    public int getDanio() {
        return danio;
    }

    // Distancia a la que pegan las armas de mano. Las pistolas no la usan: dañan solo si la bala toca.
    public float getAlcance() {
        return alcance;
    }

    public float getEnfriamiento() {
        return enfriamiento;
    }

    public boolean esDeFuego() {
        return deFuego;
    }
}
