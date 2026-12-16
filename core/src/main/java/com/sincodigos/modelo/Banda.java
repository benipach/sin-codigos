package com.sincodigos.modelo;

import com.badlogic.gdx.math.MathUtils;

// la banda del enemigo, cuánto paga al morir y con qué armas puede aparecer
// los amarillos pagan más y llevan mejores armas, pero matarlos baja la reputación
public enum Banda {
    //      plata mín y máx (en miles), probabilidad de venir armado, armas posibles
    QUISPE( 10, 30, 0.6f, Arma.CUCHILLO, Arma.PISTOLA_22),                    // los rojos
    TERCERA(40, 80, 0.8f, Arma.MACHETE, Arma.PISTOLA_9MM, Arma.MAGNUM_357);   // los amarillos

    private final int plataMinima;
    private final int plataMaxima;
    private final float probabilidadArma;
    private final Arma[] armas;

    Banda(int plataMinima, int plataMaxima, float probabilidadArma, Arma... armas) {
        this.plataMinima = plataMinima;
        this.plataMaxima = plataMaxima;
        this.probabilidadArma = probabilidadArma;
        this.armas = armas;
    }

    // se sortea al morir, en miles para que queden montos redondos
    public int sortearPlata() {
        return MathUtils.random(plataMinima, plataMaxima) * 1000;
    }

    // se sortea al aparecer, PUNIO es que salió sin arma
    public Arma sortearArma() {
        if (!MathUtils.randomBoolean(probabilidadArma)) {
            return Arma.PUNIO;
        }
        return armas[MathUtils.random(armas.length - 1)];
    }
}
