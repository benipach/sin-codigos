package com.sincodigos.modelo;

// La reputación con una banda: un número de 0 a MAXIMA del que sale el nivel.
// El 0 es lo peor, pero la barra igual muestra un pedacito para que no se vea vacía.
public class Reputacion {
    public static final int MAXIMA = 8;           // de 0 a 8: tres puntos por nivel
    private static final int TOPE_AMENAZA = 2;    // de 0 a 2: amenaza
    private static final int PISO_AMIGABLE = 6;   // de 6 a 8: amigable (de 3 a 5: neutral)

    private int valor;

    public Reputacion(int valorInicial) {
        valor = valorInicial;
    }

    public void subir(int cantidad) {
        valor = Math.min(MAXIMA, valor + cantidad);
    }

    public void bajar(int cantidad) {
        valor = Math.max(0, valor - cantidad);
    }

    public NivelReputacion getNivel() {
        if (valor <= TOPE_AMENAZA) {
            return NivelReputacion.AMENAZA;
        }
        if (valor >= PISO_AMIGABLE) {
            return NivelReputacion.AMIGABLE;
        }
        return NivelReputacion.NEUTRAL;
    }

    public int getValor() {
        return valor;
    }
}
