package com.sincodigos.modelo;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.maps.objects.RectangleMapObject;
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
    private static final String CAPA_ARMAS = "armas";
    private static final float MARGEN_ENTIDAD = 4f;
    private static final float TAMANIO_ARMA = 32f;
    private static final String CAPA_SPAWNS = "spawns";
    private static final String SPAWN_TERCERA = "tercera";
    private static final int CANTIDAD_TERCERA = 10;
    private static final int REPUTACION_INICIAL_TERCERA = 6;
    private static final int REPUTACION_FIJA_QUISPE = 1;

    private final Mapa mapa;
    private final Jugador jugador;
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Puerta> puertas = new ArrayList<>();
    private final List<EventoMundo> eventos = new ArrayList<>();
    private final List<ArmaEnElPiso> armas = new ArrayList<>();
    private final List<Bala> balas = new ArrayList<>();
    private final int itemsTotales;
    private final Reputacion reputacionTercera = new Reputacion(REPUTACION_INICIAL_TERCERA);
    // La de los rojos es simbólica: nunca cambia.
    private final Reputacion reputacionQuispe = new Reputacion(REPUTACION_FIJA_QUISPE);

    private EstadoPartida estadoPartida = EstadoPartida.EN_CURSO;
    private Interactuable interactuableCercano;

    public Mundo(Mapa mapa) {

        this.mapa = mapa;

        // Las posiciones iniciales vienen de las capas de objetos del mapa de Tiled.
        Rectangle inicio = mapa.getRectangulos(CAPA_INICIO).get(0);
        jugador = new Jugador(inicio.x + MARGEN_ENTIDAD, inicio.y + MARGEN_ENTIDAD);

        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_ENEMIGOS)) {
            enemigos.add(new Enemigo(rectangulo.x + MARGEN_ENTIDAD, rectangulo.y + MARGEN_ENTIDAD, Banda.QUISPE));
        }
        // Los amarillos aparecen en los primeros puntos "tercera" de la capa de spawns.
        int amarillos = 0;
        for (RectangleMapObject objeto : mapa.getObjetos(CAPA_SPAWNS)) {
            if (SPAWN_TERCERA.equals(objeto.getName()) && amarillos < CANTIDAD_TERCERA) {
                Rectangle punto = objeto.getRectangle();
                enemigos.add(new Enemigo(punto.x + MARGEN_ENTIDAD, punto.y + MARGEN_ENTIDAD, Banda.TERCERA));
                amarillos++;
            }
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_ITEMS)) {
            items.add(new Item(rectangulo));
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_PUERTAS)) {
            puertas.add(new Puerta(rectangulo));
        }
        // En Tiled, el nombre de cada objeto dice qué arma es (los mismos del enum Arma).
        for (RectangleMapObject objeto : mapa.getObjetos(CAPA_ARMAS)) {
            armas.add(new ArmaEnElPiso(Arma.valueOf(objeto.getName()), objeto.getRectangle()));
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
        actualizarBalas(delta);

        for (Enemigo enemigo : enemigos) {
            enemigo.actualizar(delta, jugador, esHostil(enemigo.getBanda()), this);
            if (enemigo.intentarAtacar(jugador)) {
                eventos.add(EventoMundo.DANIO_RECIBIDO);
            }
        }

        recogerItems();
        recogerArmas();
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
        // Un arma que no tiene, pisada con la hotbar llena y una casilla elegida.
        for (ArmaEnElPiso armaEnElPiso : armas) {
            if (!armaEnElPiso.estaRecogida() && armaEnElPiso.getLimites().overlaps(jugador.getLimites())
                    && !jugador.tieneArma(armaEnElPiso.getArma()) && !jugador.hayCasillaLibre()) {
                CambioDeArma cambio = new CambioDeArma(jugador, armaEnElPiso);
                if (cambio.estaDisponible()) {
                    interactuableCercano = cambio;
                    return;
                }
            }
        }
    }

    private void interactuar() {

        if (interactuableCercano == null) {
            return;
        }
        interactuableCercano.interactuar();
        eventos.add(interactuableCercano instanceof Puerta
            ? EventoMundo.PUERTA_ABIERTA : EventoMundo.ITEM_RECOGIDO);
        interactuableCercano = null;
    }

    private void atacar() {

        if (!jugador.puedeAtacar()) {
            return;
        }

        jugador.registrarAtaque();
        Arma arma = jugador.getArma();
        eventos.add(arma.esDeFuego() ? EventoMundo.DISPARO : EventoMundo.ATAQUE);

        if (arma.esDeFuego()) {
            // Las pistolas no dañan al instante: sale una bala hacia donde mira el jugador.
            balas.add(new Bala(jugador.getCentroX(), jugador.getCentroY(), jugador.getDireccion(), arma));
            return;
        }

        for (Enemigo enemigo : enemigos) {
            if (jugador.distanciaA(enemigo) <= arma.getAlcance()) {
                daniar(enemigo, arma.getDanio());
            }
        }
        enemigos.removeIf(enemigo -> !enemigo.estaViva());
    }

    private void daniar(Enemigo enemigo, int danio) {
        enemigo.recibirDanio(danio);
        if (!enemigo.estaViva()) {
            eventos.add(EventoMundo.ENEMIGO_DERROTADO);
            if (enemigo.getBanda() == Banda.TERCERA) {
                reputacionTercera.bajar(1);
            }
        }
    }

    private boolean esHostil(Banda banda) {
        return getReputacion(banda).getNivel() == NivelReputacion.AMENAZA;
    }

    public Reputacion getReputacion(Banda banda) {
        return banda == Banda.QUISPE ? reputacionQuispe : reputacionTercera;
    }

    // Mueve cada bala y la saca si chocó con una pared o le pegó a un enemigo.
    private void actualizarBalas(float delta) {

        for (int i = balas.size() - 1; i >= 0; i--) {
            Bala bala = balas.get(i);
            bala.actualizar(delta);

            boolean terminada = hayColision(bala.getLimites());
            for (Enemigo enemigo : enemigos) {
                if (!terminada && enemigo.estaViva() && enemigo.getLimites().overlaps(bala.getLimites())) {
                    daniar(enemigo, bala.getDanio());
                    terminada = true;
                }
            }
            if (terminada) {
                balas.remove(i);
            }
        }
        enemigos.removeIf(enemigo -> !enemigo.estaViva());
    }

    public List<Bala> getBalas() {
        return balas;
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

    private void recogerArmas() {

        for (ArmaEnElPiso armaEnElPiso : armas) {
            if (!armaEnElPiso.getLimites().overlaps(jugador.getLimites())) {
                armaEnElPiso.setRecienSoltada(false); // ya se alejó: se puede volver a juntar
            } else if (!armaEnElPiso.estaRecogida() && !armaEnElPiso.esRecienSoltada()
                    && jugador.agregarArma(armaEnElPiso.getArma())) {
                armaEnElPiso.recoger();
                eventos.add(EventoMundo.ITEM_RECOGIDO);
            }
        }
    }

    // Deja en el piso el arma de la casilla elegida. Con el puño no hace nada.
    public void soltarArma() {

        if (jugador.getCasillaElegida() < 0) {
            return;
        }
        Rectangle lugar = new Rectangle(jugador.getCentroX() - TAMANIO_ARMA / 2f,
            jugador.getCentroY() - TAMANIO_ARMA / 2f, TAMANIO_ARMA, TAMANIO_ARMA);
        armas.add(new ArmaEnElPiso(jugador.soltarArma(), lugar));

        // La soltada (y cualquier otra que tenga abajo) no se junta hasta que se aleje.
        for (ArmaEnElPiso armaEnElPiso : armas) {
            if (armaEnElPiso.getLimites().overlaps(jugador.getLimites())) {
                armaEnElPiso.setRecienSoltada(true);
            }
        }
    }

    public List<ArmaEnElPiso> getArmas() {
        return armas;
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
