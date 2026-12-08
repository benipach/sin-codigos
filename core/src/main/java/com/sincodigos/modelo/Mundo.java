package com.sincodigos.modelo;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.sincodigos.mapa.Mapa;

// Un lugar del juego (el barrio o un interior): tiene sus enemigos, lo que está tirado y sus
// puertas, y aplica las reglas (colisiones, daño, recompensas, interacción, victoria y derrota).
// No dibuja ni reproduce sonidos: avisa lo que pasa mediante EventoMundo.
public class Mundo {
    private static final String CAPA_INICIO = "inicio";
    private static final String CAPA_ENEMIGOS = "enemigos";
    private static final String CAPA_PUERTAS = "puertas";
    private static final String CAPA_ARMAS = "armas";
    private static final float MARGEN_ENTIDAD = 4f;
    private static final float TAMANIO_ARMA = 32f;
    private static final float SEPARACION_BOTIN = 24f;
    private static final String CAPA_SPAWNS = "spawns";
    private static final String SPAWN_TERCERA = "tercera";
    private static final int CANTIDAD_TERCERA = 10;
    private static final String CAPA_ACCESOS = "accesos";
    private static final String CAPA_MISIONES = "misiones";

    private final Mapa mapa;
    private final Partida partida;
    private final Jugador jugador;
    private final List<Acceso> accesos = new ArrayList<>();
    private final List<PuntoDeMision> puntosDeMision = new ArrayList<>();
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Aliado> aliados = new ArrayList<>();
    private final List<Puerta> puertas = new ArrayList<>();
    private final List<EventoMundo> eventos = new ArrayList<>();
    private final List<ArmaEnElPiso> armas = new ArrayList<>();
    private final List<Billete> billetes = new ArrayList<>();
    private final List<Bala> balas = new ArrayList<>();

    private EstadoPartida estadoPartida = EstadoPartida.EN_CURSO;
    private Interactuable interactuableCercano;
    private String destinoPendiente;
    // Dónde estaba el jugador la última vez que estuvo en este mapa.
    private float posicionJugadorX;
    private float posicionJugadorY;

    public Mundo(Mapa mapa, Partida partida) {

        this.mapa = mapa;
        this.partida = partida;
        this.jugador = partida.getJugador();

        // Las posiciones iniciales vienen de las capas de objetos del mapa de Tiled.
        Rectangle inicio = mapa.getRectangulos(CAPA_INICIO).get(0);
        posicionJugadorX = inicio.x + MARGEN_ENTIDAD;
        posicionJugadorY = inicio.y + MARGEN_ENTIDAD;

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
        // Nuestra banda: en la capa de spawns, el nombre "verde" es un pandillero cualquiera.
        for (RectangleMapObject objeto : mapa.getObjetos(CAPA_SPAWNS)) {
            Rectangle punto = objeto.getRectangle();
            TipoAliado tipo = null;
            if ("verde".equals(objeto.getName())) {
                tipo = TipoAliado.PANDILLERO;
            } else if ("leno".equals(objeto.getName())) {
                tipo = TipoAliado.LENO;
            } else if ("laffonteine".equals(objeto.getName())) {
                tipo = TipoAliado.LAFFONTEINE;
            }
            if (tipo != null) {
                aliados.add(new Aliado(punto.x + MARGEN_ENTIDAD, punto.y + MARGEN_ENTIDAD, tipo));
            }
        }
        // En Tiled, el nombre de cada acceso es el mapa al que lleva.
        for (RectangleMapObject objeto : mapa.getObjetos(CAPA_ACCESOS)) {
            accesos.add(new Acceso(objeto.getRectangle(), objeto.getName(), this));
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_MISIONES)) {
            puntosDeMision.add(new PuntoDeMision(rectangulo, partida.getMision()));
        }
        for (Rectangle rectangulo : mapa.getRectangulos(CAPA_PUERTAS)) {
            puertas.add(new Puerta(rectangulo));
        }
        // En Tiled, el nombre de cada objeto dice qué arma es (los mismos del enum Arma).
        for (RectangleMapObject objeto : mapa.getObjetos(CAPA_ARMAS)) {
            armas.add(new ArmaEnElPiso(Arma.valueOf(objeto.getName()), objeto.getRectangle()));
        }
    }

    // Al entrar a este mapa se pone al jugador donde corresponde.
    public void entrar() {
        jugador.setPosicion(posicionJugadorX, posicionJugadorY);
    }

    public void pedirViaje(String destino) {
        posicionJugadorX = jugador.getPosicionX();
        posicionJugadorY = jugador.getPosicionY();
        balas.clear();
        destinoPendiente = destino;
    }

    // El mapa al que hay que pasar, o null si no hay que cambiar. Se lee una sola vez.
    public String consumirDestino() {
        String destino = destinoPendiente;
        destinoPendiente = null;
        return destino;
    }
    // Después de morir: el jugador recupera la vida y este lugar vuelve a funcionar.
    // Se pierden la plata, las armas y la misión en curso. La reputación queda igual.
    public void revivirJugador() {
        jugador.curarDelTodo();
        jugador.perderTodo();
        partida.getMision().cancelar();
        balas.clear();
        estadoPartida = EstadoPartida.EN_CURSO;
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

        for (Aliado aliado : aliados) {
            aliado.actualizar(delta, this);
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.actualizar(delta, jugador, esHostil(enemigo.getBanda()), this);
            if (enemigo.intentarAtacar(jugador)) {
                eventos.add(EventoMundo.DANIO_RECIBIDO);
            }
        }

        recogerBilletes();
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
        for (Acceso acceso : accesos) {
            if (acceso.getAreaInteraccion().overlaps(jugador.getLimites())) {
                interactuableCercano = acceso;
                return;
            }
        }
        for (PuntoDeMision punto : puntosDeMision) {
            if (punto.estaDisponible() && punto.getAreaInteraccion().overlaps(jugador.getLimites())) {
                interactuableCercano = punto;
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
        eventos.add(interactuableCercano instanceof Puerta || interactuableCercano instanceof Acceso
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
                partida.getReputacion(Banda.TERCERA).bajar(1);
            }
            dejarRecompensa(enemigo);
        }
    }

    private boolean esHostil(Banda banda) {
        return getReputacion(banda).getNivel() == NivelReputacion.AMENAZA;
    }

    public Reputacion getReputacion(Banda banda) {
        return partida.getReputacion(banda);
    }

    // Donde murió queda un billete y, si estaba armado, su arma al lado.
    private void dejarRecompensa(Enemigo enemigo) {

        billetes.add(new Billete(cuadradoEn(enemigo.getCentroX(), enemigo.getCentroY()),
            enemigo.getBanda().sortearPlata()));

        if (enemigo.getArma() != Arma.PUNIO) {
            armas.add(new ArmaEnElPiso(enemigo.getArma(),
                cuadradoEn(enemigo.getCentroX() + SEPARACION_BOTIN, enemigo.getCentroY())));
        }
    }

    private void recogerBilletes() {

        for (Billete billete : billetes) {
            if (!billete.estaRecogido() && billete.getLimites().overlaps(jugador.getLimites())) {
                billete.recoger();
                jugador.sumarPlata(billete.getPlata());
                partida.getMision().sumarPlata(billete.getPlata());
                eventos.add(EventoMundo.ITEM_RECOGIDO);
            }
        }
    }

    public List<Billete> getBilletes() {
        return billetes;
    }

    private Rectangle cuadradoEn(float centroX, float centroY) {
        return new Rectangle(centroX - TAMANIO_ARMA / 2f, centroY - TAMANIO_ARMA / 2f, TAMANIO_ARMA, TAMANIO_ARMA);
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
        Rectangle lugar = cuadradoEn(jugador.getCentroX(), jugador.getCentroY());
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
        } else if (partida.getMision().estaCumplida()) {
            // Cumplir una misión no corta el juego: se avisa y se sigue en modo libre.
            partida.getMision().terminar();
            eventos.add(EventoMundo.MISION_COMPLETADA);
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

    public List<Aliado> getAliados() {
        return aliados;
    }

    public List<Enemigo> getEnemigos() {
        return enemigos;
    }

    public List<Puerta> getPuertas() {
        return puertas;
    }

    public Mision getMision() {
        return partida.getMision();
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public Interactuable getInteractuableCercano() {
        return interactuableCercano;
    }
}
