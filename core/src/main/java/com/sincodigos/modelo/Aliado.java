package com.sincodigos.modelo;

// Alguien de nuestra banda (los verdes). Por ahora solo pasea: no pelea ni recibe daño.
public class Aliado extends Personaje {
    public static final float TAMANIO = 24f;

    private final TipoAliado tipo;

    public Aliado(float posicionX, float posicionY, TipoAliado tipo) {
        super(posicionX, posicionY, TAMANIO, 1);
        this.tipo = tipo;
    }

    public void actualizar(float delta, Mundo mundo) {
        pasear(delta, mundo);
    }

    public TipoAliado getTipo() {
        return tipo;
    }
}
