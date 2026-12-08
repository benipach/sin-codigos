package com.sincodigos.modelo;

import com.badlogic.gdx.math.MathUtils;

// Base de los personajes que maneja la computadora (enemigos y aliados): saben pasear.
// Cada tanto sortean para dónde ir (o quedarse quietos). Aparecen en la zona de su banda
// y después andan por donde quieran.
public abstract class Personaje extends Entidad {
    private static final float VELOCIDAD_PASEO = 35f;

    private float tiempoHastaCambiar;
    private Direccion rumbo;  // null = quedarse quieto

    protected Direccion direccion = Direccion.ABAJO;
    protected boolean moviendose;

    protected Personaje(float posicionX, float posicionY, float tamanio, int vidaMaxima) {
        super(posicionX, posicionY, tamanio, tamanio, vidaMaxima);
    }

    protected void pasear(float delta, Mundo mundo) {

        tiempoHastaCambiar -= delta;
        if (tiempoHastaCambiar <= 0f) {
            tiempoHastaCambiar = MathUtils.random(1f, 3f);
            rumbo = elegirRumbo();
        }

        moviendose = rumbo != null;
        if (!moviendose) {
            return;
        }
        direccion = rumbo;

        float paso = VELOCIDAD_PASEO * delta;
        float antesX = posicionX;
        float antesY = posicionY;
        switch (rumbo) {
            case ARRIBA:
                moverConColisiones(0f, paso, mundo);
                break;
            case ABAJO:
                moverConColisiones(0f, -paso, mundo);
                break;
            case IZQUIERDA:
                moverConColisiones(-paso, 0f, mundo);
                break;
            case DERECHA:
                moverConColisiones(paso, 0f, mundo);
                break;
        }
        // Si chocó, en el próximo cuadro elige otro rumbo.
        if (posicionX == antesX && posicionY == antesY) {
            tiempoHastaCambiar = 0f;
        }
    }

    private Direccion elegirRumbo() {

        // Una de cada tres veces se queda quieto.
        if (MathUtils.randomBoolean(0.33f)) {
            return null;
        }
        return Direccion.values()[MathUtils.random(Direccion.values().length - 1)];
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public boolean estaMoviendose() {
        return moviendose;
    }
}
