package com.sincodigos.modelo;

import com.badlogic.gdx.math.MathUtils;

// A qué banda pertenece un enemigo, cuánto paga al morir y con qué armas puede aparecer.
// Los amarillos pagan más y llevan mejores armas, pero matarlos baja la reputación.
public enum Banda {
    //      plata mínima y máxima (en miles), probabilidad de aparecer armado, armas que puede llevar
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

    // Se sortea cuando el enemigo muere. Va en miles para que salgan montos redondos.
    public int sortearPlata() {
        return MathUtils.random(plataMinima, plataMaxima) * 1000;
    }

    // Se sortea cuando el enemigo aparece. PUNIO significa que salió desarmado.
    public Arma sortearArma() {
        if (!MathUtils.randomBoolean(probabilidadArma)) {
            return Arma.PUNIO;
        }
        return armas[MathUtils.random(armas.length - 1)];
    }
}
