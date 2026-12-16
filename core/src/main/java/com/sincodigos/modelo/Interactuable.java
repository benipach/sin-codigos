package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// todo lo que se activa con E estando cerca (puertas, NPCs, palancas...)
public interface Interactuable {

    // zona alrededor donde se puede interactuar
    Rectangle getAreaInteraccion();

    // lo que pasa al apretar E
    void interactuar();

    // si todavía se puede usar (una puerta abierta no se abre de nuevo)
    boolean estaDisponible();

    // mensaje del hud mientras estás cerca
    String getTextoIndicacion();
}
