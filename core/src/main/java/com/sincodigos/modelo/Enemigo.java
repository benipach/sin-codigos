package com.sincodigos.modelo;

// Enemigo con IA simple de tres estados:
// IDLE (quieto) -> CHASE (persigue si el jugador entra en su rango de detección)
// -> ATTACK (golpea si el jugador está muy cerca).
public class Enemigo extends Entidad {
    public static final float TAMANIO = 24f;
    public static final int VIDA_MAXIMA = 3;
    public static final float VELOCIDAD = 70f;
    public static final float RANGO_DETECCION = 160f;
    public static final float RANGO_PERDIDA = 240f;
    public static final float RANGO_ATAQUE = 30f;
    public static final int DANIO_ATAQUE = 10;
    public static final float ENFRIAMIENTO_ATAQUE = 1f;

    private EstadoIA estado = EstadoIA.IDLE;
    private float tiempoHastaProximoAtaque;

    public Enemigo(float posicionX, float posicionY) {
        super(posicionX, posicionY, TAMANIO, TAMANIO, VIDA_MAXIMA);
    }

    public void actualizar(float delta, Jugador jugador, Mundo mundo) {

        tiempoHastaProximoAtaque = Math.max(0f, tiempoHastaProximoAtaque - delta);

        actualizarEstado(distanciaA(jugador));

        if (estado == EstadoIA.CHASE) {
            perseguir(delta, jugador, mundo);
        }
    }

    // Decide el estado según la distancia al jugador. Una vez que lo persigue, lo sigue hasta que
    // se aleja más de RANGO_PERDIDA (mayor que RANGO_DETECCION) para que no titube en el borde.
    private void actualizarEstado(float distancia) {

        if (distancia <= RANGO_ATAQUE) {
            estado = EstadoIA.ATTACK;
        } else if (distancia <= RANGO_DETECCION) {
            estado = EstadoIA.CHASE;
        } else if (estado != EstadoIA.IDLE && distancia <= RANGO_PERDIDA) {
            estado = EstadoIA.CHASE;
        } else {
            estado = EstadoIA.IDLE;
        }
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
    }

    // Si está en ATTACK y ya pasó el enfriamiento, golpea. Devuelve true si el golpe llegó.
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

    public EstadoIA getEstado() {
        return estado;
    }
}
