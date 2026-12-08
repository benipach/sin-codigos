package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Todo lo que el jugador puede activar apretando E cuando está cerca (puertas, NPCs, palancas...).
public interface Interactuable {

    // Zona alrededor del objeto en la que el jugador puede interactuar.
    Rectangle getAreaInteraccion();

    // Lo que pasa cuando el jugador aprieta E.
    void interactuar();

    // Si todavía se puede usar (una puerta ya abierta no vuelve a abrirse).
    boolean estaDisponible();

    // Mensaje que se muestra en el HUD mientras el jugador está cerca.
    String getTextoIndicacion();
}
