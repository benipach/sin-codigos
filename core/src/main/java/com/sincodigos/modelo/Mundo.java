package com.sincodigos.modelo;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Rectangle;
import com.sincodigos.mapa.Mapa;

// El mundo de la partida: tiene al jugador, los enemigos, los ítems y las puertas, y aplica
// las reglas (colisiones, daño, recoger ítems, interacción, victoria y derrota).
// No dibuja ni reproduce sonidos: avisa lo que pasa mediante EventoMundo.
public class Mundo {
    private static final String CAPA_INICIO = "inicio";
    private static final String CAPA_ITEMS = "items";
    private static final String CAPA_ENEMIGOS = "enemigos";
    private static final String CAPA_PUERTAS = "puertas";
    private static final float MARGEN_ENTIDAD = 4f;

    private final Mapa mapa;
    private final Jugador jugador;
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Puerta> puertas = new ArrayList<>();
    private final List<EventoMundo> eventos = new ArrayList<>();
    private final int itemsTotales;

    private EstadoPartida estadoPartida = EstadoPartida.EN_CURSO;
    private Interactuable interactuableCercano;

    public Mundo(Mapa mapa) {

        this.mapa = mapa;

        // Las posiciones iniciales vienen de las capas de objetos del mapa de Tiled.
        Rectangle inicio = mapa.getRectangulos(CAPA_INICIO).get(0);
        jugador = new Jugador(inicio.x + MARGEN_ENTIDAD, inicio.y + MARGEN_ENTIDAD);

        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_ENEMIGOS)) {
            enemigos.add(new Enemigo(rectangulo.x + MARGEN_ENTIDAD, rectangulo.y + MARGEN_ENTIDAD));
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_ITEMS)) {
            items.add(new Item(rectangulo));
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_PUERTAS)) {
            puertas.add(new Puerta(rectangulo));
        }

        itemsTotales = items.size();
    }

    // Un paso de la simulación. Recibe lo que el jugador quiere hacer en este cuadro.
    public void actualizar(float delta, float direccionX, float direccionY,
                           boolean quiereAtacar, boolean quiereInteractuar) {

        if (estadoPartida != EstadoPartida.EN_CURSO) {
            return;
        }

        jugador.actualizar(delta, direccionX, direccionY, this);

        buscarInteractuableCercano();
        if (quiereInteractuar) {
            interactuar();
        }
        if (quiereAtacar) {
            atacar();
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.actualizar(delta, jugador, this);
            if (enemigo.intentarAtacar(jugador)) {
                eventos.add(EventoMundo.DANIO_RECIBIDO);
            }
        }

        recogerItems();
        actualizarEstadoPartida();
    }

    // Colisión de un rectángulo contra las paredes del mapa y las puertas cerradas.
    public boolean hayColision(Rectangle limites) {

        if (mapa.colisionaConParedes(limites)) {
            return true;
        }
        for (Puerta puerta : puertas) {
            if (puerta.bloqueaElPaso() && puerta.getLimites().overlaps(limites)) {
                return true;
            }
        }
        return false;
    }

    private void buscarInteractuableCercano() {

        interactuableCercano = null;
        for (Puerta puerta : puertas) {
            if (puerta.estaDisponible() && puerta.getAreaInteraccion().overlaps(jugador.getLimites())) {
                interactuableCercano = puerta;
                return;
            }
        }
    }

    private void interactuar() {

        if (interactuableCercano == null) {
            return;
        }
        interactuableCercano.interactuar();
        eventos.add(EventoMundo.PUERTA_ABIERTA);
    }

    private void atacar() {

        if (!jugador.puedeAtacar()) {
            return;
        }

        jugador.registrarAtaque();
        eventos.add(EventoMundo.ATAQUE);

        for (Enemigo enemigo : enemigos) {
            if (jugador.distanciaA(enemigo) <= Jugador.ALCANCE_ATAQUE) {
                enemigo.recibirDanio(Jugador.DANIO_ATAQUE);
                if (!enemigo.estaViva()) {
                    eventos.add(EventoMundo.ENEMIGO_DERROTADO);
                }
            }
        }
        enemigos.removeIf(enemigo -> !enemigo.estaViva());
    }

    private void recogerItems() {

        for (Item item : items) {
            if (!item.estaRecogido() && item.getLimites().overlaps(jugador.getLimites())) {
                item.recoger();
                jugador.sumarItem();
                eventos.add(EventoMundo.ITEM_RECOGIDO);
            }
        }
    }

    private void actualizarEstadoPartida() {

        if (!jugador.estaViva()) {
            estadoPartida = EstadoPartida.DERROTA;
        } else if (jugador.getItemsRecogidos() >= itemsTotales) {
            estadoPartida = EstadoPartida.VICTORIA;
        }
    }

    public List<EventoMundo> getEventos() {
        return eventos;
    }

    public void limpiarEventos() {
        eventos.clear();
    }

    public Jugador getJugador() {
        return jugador;
    }

    public List<Enemigo> getEnemigos() {
        return enemigos;
    }

    public List<Item> getItems() {
        return items;
    }

    public List<Puerta> getPuertas() {
        return puertas;
    }

    public int getItemsTotales() {
        return itemsTotales;
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public Interactuable getInteractuableCercano() {
        return interactuableCercano;
    }
}
