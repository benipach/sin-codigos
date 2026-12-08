package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Lugar donde se aprieta E para pasar a otro mapa (entrar al refugio o salir).
public class Acceso implements Interactuable {
    private final Rectangle area;
    private final String destino;
    private final Mundo mundo;

    public Acceso(Rectangle area, String destino, Mundo mundo) {
        this.area = area;
        this.destino = destino;
        this.mundo = mundo;
    }

    @Override
    public Rectangle getAreaInteraccion() {
        return area;
    }

    @Override
    public void interactuar() {
        mundo.pedirViaje(destino);
    }

    @Override
    public boolean estaDisponible() {
        return true;
    }

    @Override
    public String getTextoIndicacion() {
        return "barrio".equals(destino) ? "E - Salir al barrio" : "E - Entrar al " + destino;
    }
}
