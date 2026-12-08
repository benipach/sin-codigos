package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Lo que se puede hacer con E cuando se pisa un arma y la hotbar está llena:
// cambiar el arma de la casilla elegida por la del piso.
public class CambioDeArma implements Interactuable {
    private final Jugador jugador;
    private final ArmaEnElPiso armaEnElPiso;

    public CambioDeArma(Jugador jugador, ArmaEnElPiso armaEnElPiso) {
        this.jugador = jugador;
        this.armaEnElPiso = armaEnElPiso;
    }

    @Override
    public void interactuar() {
        armaEnElPiso.setArma(jugador.cambiarArmaElegida(armaEnElPiso.getArma()));
    }

    @Override
    public Rectangle getAreaInteraccion() {
        return armaEnElPiso.getLimites();
    }

    @Override
    public boolean estaDisponible() {
        return jugador.getCasillaElegida() >= 0;
    }

    @Override
    public String getTextoIndicacion() {
        return "E - Cambiar " + jugador.getArma().getNombre() + " por " + armaEnElPiso.getArma().getNombre();
    }
}
