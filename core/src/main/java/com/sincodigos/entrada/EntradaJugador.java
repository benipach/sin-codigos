package com.sincodigos.entrada;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

// Procesa el teclado de la partida. Las teclas de movimiento quedan "apretadas" mientras se
// mantienen; las acciones (atacar, interactuar, pausa...) quedan pendientes hasta que la pantalla
// las consume con los métodos consumirXxx(), así cada pulsación se usa una sola vez.
public class EntradaJugador extends InputAdapter {
    private boolean arriba;
    private boolean abajo;
    private boolean izquierda;
    private boolean derecha;

    private boolean ataquePendiente;
    private boolean interaccionPendiente;
    private boolean pausaPendiente;
    private boolean salirPendiente;
    private boolean silencioPendiente;
    private boolean subirVolumenPendiente;
    private boolean bajarVolumenPendiente;

    @Override
    public boolean keyDown(int tecla) {

        switch (tecla) {
            case Input.Keys.W:
            case Input.Keys.UP:
                arriba = true;
                return true;
            case Input.Keys.S:
            case Input.Keys.DOWN:
                abajo = true;
                return true;
            case Input.Keys.A:
            case Input.Keys.LEFT:
                izquierda = true;
                return true;
            case Input.Keys.D:
            case Input.Keys.RIGHT:
                derecha = true;
                return true;
            case Input.Keys.SPACE:
                ataquePendiente = true;
                return true;
            case Input.Keys.E:
                interaccionPendiente = true;
                return true;
            case Input.Keys.ESCAPE:
                pausaPendiente = true;
                return true;
            case Input.Keys.Q:
                salirPendiente = true;
                return true;
            case Input.Keys.M:
                silencioPendiente = true;
                return true;
            case Input.Keys.PLUS:
            case Input.Keys.EQUALS:
            case Input.Keys.NUMPAD_ADD:
                subirVolumenPendiente = true;
                return true;
            case Input.Keys.MINUS:
            case Input.Keys.NUMPAD_SUBTRACT:
                bajarVolumenPendiente = true;
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean keyUp(int tecla) {

        switch (tecla) {
            case Input.Keys.W:
            case Input.Keys.UP:
                arriba = false;
                return true;
            case Input.Keys.S:
            case Input.Keys.DOWN:
                abajo = false;
                return true;
            case Input.Keys.A:
            case Input.Keys.LEFT:
                izquierda = false;
                return true;
            case Input.Keys.D:
            case Input.Keys.RIGHT:
                derecha = false;
                return true;
            default:
                return false;
        }
    }

    // -1 izquierda, 0 quieto, 1 derecha.
    public float getDireccionX() {
        return (derecha ? 1f : 0f) - (izquierda ? 1f : 0f);
    }

    // -1 abajo, 0 quieto, 1 arriba (en LibGDX el eje Y crece hacia arriba).
    public float getDireccionY() {
        return (arriba ? 1f : 0f) - (abajo ? 1f : 0f);
    }

    public boolean consumirAtaque() {
        boolean valor = ataquePendiente;
        ataquePendiente = false;
        return valor;
    }

    public boolean consumirInteraccion() {
        boolean valor = interaccionPendiente;
        interaccionPendiente = false;
        return valor;
    }

    public boolean consumirPausa() {
        boolean valor = pausaPendiente;
        pausaPendiente = false;
        return valor;
    }

    public boolean consumirSalir() {
        boolean valor = salirPendiente;
        salirPendiente = false;
        return valor;
    }

    public boolean consumirSilencio() {
        boolean valor = silencioPendiente;
        silencioPendiente = false;
        return valor;
    }

    public boolean consumirSubirVolumen() {
        boolean valor = subirVolumenPendiente;
        subirVolumenPendiente = false;
        return valor;
    }

    public boolean consumirBajarVolumen() {
        boolean valor = bajarVolumenPendiente;
        bajarVolumenPendiente = false;
        return valor;
    }
}
