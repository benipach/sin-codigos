package com.sincodigos.modelo;

// La reputación con una banda: un número de 0 a MAXIMA del que sale el nivel.
public class Reputacion {
    public static final int MAXIMA = 9;           // tres puntos por nivel, un tercio de la barra
    private static final int TOPE_AMENAZA = 3;    // de 0 a 3: amenaza
    private static final int PISO_AMIGABLE = 7;   // de 7 a 9: amigable (de 4 a 6: neutral)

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
