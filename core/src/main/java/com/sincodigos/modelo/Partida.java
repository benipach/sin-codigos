package com.sincodigos.modelo;

// Lo que se conserva al pasar de un mapa a otro: el jugador (vida, armas y plata),
// la reputación y la misión. Cada Mundo (barrio, refugio) usa la misma Partida.
public class Partida {
    private static final int REPUTACION_INICIAL_TERCERA = 5;
    private static final int REPUTACION_FIJA_QUISPE = 0;

    private final Jugador jugador = new Jugador(0f, 0f);
    private final Mision mision = new Mision();
    private final Reputacion reputacionTercera = new Reputacion(REPUTACION_INICIAL_TERCERA);
    // La de los rojos es simbólica: nunca cambia.
    private final Reputacion reputacionQuispe = new Reputacion(REPUTACION_FIJA_QUISPE);

    public Jugador getJugador() {
        return jugador;
    }

    public Mision getMision() {
        return mision;
    }

    public Reputacion getReputacion(Banda banda) {
        return banda == Banda.QUISPE ? reputacionQuispe : reputacionTercera;
    }
}
