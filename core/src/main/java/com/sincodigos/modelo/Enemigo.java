package com.sincodigos.modelo;

// enemigo con una IA de tres estados
// IDLE (pasea) -> CHASE (persigue si te detecta) -> ATTACK (golpea si estás muy cerca)
public class Enemigo extends Personaje {
    public static final float TAMANIO = 24f;
    public static final int VIDA_MAXIMA = 3;
    public static final float VELOCIDAD = 70f;
    public static final float RANGO_DETECCION = 160f;
    public static final float RANGO_PERDIDA = 240f;
    public static final float RANGO_ALERTA = 500f;
    public static final float RANGO_ATAQUE = 30f;
    public static final int DANIO_ATAQUE = 10;
    public static final float ENFRIAMIENTO_ATAQUE = 1f;

    private final Banda banda;
    private final Arma arma;
    private EstadoIA estado = EstadoIA.IDLE;
    private float tiempoHastaProximoAtaque;
    private boolean alertado;

    public Enemigo(float posicionX, float posicionY, Banda banda) {
        super(posicionX, posicionY, TAMANIO, VIDA_MAXIMA);
        this.banda = banda;
        this.arma = banda.sortearArma();
    }

    // hostil = su banda te ataca apenas te ve
    public void actualizar(float delta, Jugador jugador, boolean hostil, Mundo mundo) {

        tiempoHastaProximoAtaque = Math.max(0f, tiempoHastaProximoAtaque - delta);

        // si no es hostil se queda quieto, salvo que le peguen
        if (hostil || alertado) {
            actualizarEstado(distanciaA(jugador));
        } else {
            estado = EstadoIA.IDLE;
        }

        if (estado == EstadoIA.IDLE) {
            pasear(delta, mundo);
            return;
        }
        moviendose = estado == EstadoIA.CHASE;
        if (moviendose) {
            perseguir(delta, jugador, mundo);
        }
    }

    // elige el estado según la distancia al jugador. una vez que persigue sigue hasta que
    // te alejás más de RANGO_PERDIDA (más grande que RANGO_DETECCION) así no titubea en el borde
    private void actualizarEstado(float distancia) {

        if (distancia <= RANGO_ATAQUE) {
            estado = EstadoIA.ATTACK;
        } else if (distancia <= RANGO_DETECCION) {
            estado = EstadoIA.CHASE;
        } else if (estado != EstadoIA.IDLE && distancia <= RANGO_PERDIDA) {
            estado = EstadoIA.CHASE;
        } else if (alertado && distancia <= RANGO_ALERTA) {
            estado = EstadoIA.CHASE;
        } else {
            estado = EstadoIA.IDLE;
            alertado = false;
        }
    }

    // si le pegan se alerta y viene, aunque le hayan disparado de lejos
    @Override
    public void recibirDanio(int cantidad) {
        super.recibirDanio(cantidad);
        alertado = true;
    }

    private void perseguir(float delta, Jugador jugador, Mundo mundo) {

        float diferenciaX = jugador.getCentroX() - getCentroX();
        float diferenciaY = jugador.getCentroY() - getCentroY();
        float distancia = (float) Math.sqrt(diferenciaX * diferenciaX + diferenciaY * diferenciaY);
        if (distancia == 0f) {
            return;
        }

        float desplazamientoX = diferenciaX / distancia * VELOCIDAD * delta;
        float desplazamientoY = diferenciaY / distancia * VELOCIDAD * delta;
        moverConColisiones(desplazamientoX, desplazamientoY, mundo);

        // mira para el eje donde el jugador está más lejos (costado o arriba/abajo)
        if (Math.abs(diferenciaX) > Math.abs(diferenciaY)) {
            direccion = diferenciaX > 0f ? Direccion.DERECHA : Direccion.IZQUIERDA;
        } else {
            direccion = diferenciaY > 0f ? Direccion.ARRIBA : Direccion.ABAJO;
        }
    }

    // si está en ATTACK y ya pasó el enfriamiento, golpea. true si llegó el golpe
    public boolean intentarAtacar(Jugador jugador) {

        if (estado != EstadoIA.ATTACK || tiempoHastaProximoAtaque > 0f) {
            return false;
        }

        boolean golpeo = jugador.recibirDanioConInvulnerabilidad(DANIO_ATAQUE);
        if (golpeo) {
            tiempoHastaProximoAtaque = ENFRIAMIENTO_ATAQUE;
        }
        return golpeo;
    }

    public Arma getArma() {
        return arma;
    }

    public Banda getBanda() {
        return banda;
    }

    public EstadoIA getEstado() {
        return estado;
    }
}
