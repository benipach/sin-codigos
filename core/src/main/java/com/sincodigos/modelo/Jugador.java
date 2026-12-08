package com.sincodigos.modelo;

// El personaje que controla el jugador. Se mueve en 8 direcciones, ataca cuerpo a cuerpo,
// junta ítems y tiene un instante de invulnerabilidad después de recibir daño.
public class Jugador extends Entidad {
    public static final float TAMANIO = 24f;
    public static final int VIDA_MAXIMA = 100;
    public static final float VELOCIDAD = 140f;
    public static final int DANIO_ATAQUE = 1;
    public static final float ALCANCE_ATAQUE = 44f;
    public static final float ENFRIAMIENTO_ATAQUE = 0.4f;
    public static final float TIEMPO_INVULNERABLE = 0.8f;

    private Direccion direccion = Direccion.ABAJO;
    private boolean moviendose;
    private int itemsRecogidos;
    private float tiempoHastaProximoAtaque;
    private float tiempoInvulnerable;

    public Jugador(float posicionX, float posicionY) {
        super(posicionX, posicionY, TAMANIO, TAMANIO, VIDA_MAXIMA);
    }

    // direccionX y direccionY valen -1, 0 o 1 según las teclas apretadas.
    public void actualizar(float delta, float direccionX, float direccionY, Mundo mundo) {

        tiempoHastaProximoAtaque = Math.max(0f, tiempoHastaProximoAtaque - delta);
        tiempoInvulnerable = Math.max(0f, tiempoInvulnerable - delta);

        moviendose = direccionX != 0f || direccionY != 0f;
        if (!moviendose) {
            return;
        }

        // Se normaliza el vector para que en diagonal no vaya más rápido.
        float longitud = (float) Math.sqrt(direccionX * direccionX + direccionY * direccionY);
        float desplazamientoX = direccionX / longitud * VELOCIDAD * delta;
        float desplazamientoY = direccionY / longitud * VELOCIDAD * delta;

        moverConColisiones(desplazamientoX, desplazamientoY, mundo);
        actualizarDireccion(direccionX, direccionY);
    }

    private void actualizarDireccion(float direccionX, float direccionY) {

        if (direccionY > 0f) {
            direccion = Direccion.ARRIBA;
        } else if (direccionY < 0f) {
            direccion = Direccion.ABAJO;
        }

        if (direccionX < 0f) {
            direccion = Direccion.IZQUIERDA;
        } else if (direccionX > 0f) {
            direccion = Direccion.DERECHA;
        }
    }

    public boolean puedeAtacar() {
        return tiempoHastaProximoAtaque <= 0f;
    }

    public void registrarAtaque() {
        tiempoHastaProximoAtaque = ENFRIAMIENTO_ATAQUE;
    }

    // Devuelve true si el golpe se aplicó; si está invulnerable lo ignora.
    public boolean recibirDanioConInvulnerabilidad(int cantidad) {

        if (tiempoInvulnerable > 0f) {
            return false;
        }
        recibirDanio(cantidad);
        tiempoInvulnerable = TIEMPO_INVULNERABLE;
        return true;
    }

    public void sumarItem() {
        itemsRecogidos++;
    }

    public boolean estaInvulnerable() {
        return tiempoInvulnerable > 0f;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public boolean estaMoviendose() {
        return moviendose;
    }

    public int getItemsRecogidos() {
        return itemsRecogidos;
    }
}
