package com.sincodigos.modelo;

// El personaje que controla el jugador. Se mueve en 8 direcciones, ataca cuerpo a cuerpo,
// junta plata y tiene un instante de invulnerabilidad después de recibir daño.
public class Jugador extends Entidad {
    public static final float TAMANIO = 24f;
    public static final int VIDA_MAXIMA = 100;
    public static final float VELOCIDAD = 140f;
    public static final float TIEMPO_INVULNERABLE = 0.8f;
    public static final int CANTIDAD_CASILLAS = 3;
    private static final int NINGUNA_CASILLA = -1;
    private static final float DURACION_ATAQUE = 0.2f;

    // La hotbar: cada casilla guarda un arma, o null si está vacía.
    private final Arma[] casillas = new Arma[CANTIDAD_CASILLAS];
    private int casillaElegida = NINGUNA_CASILLA;

    private Direccion direccion = Direccion.ABAJO;
    private boolean moviendose;
    private int plata;
    private float tiempoHastaProximoAtaque;
    private float tiempoInvulnerable;
    private float tiempoAtacando;

    public Jugador(float posicionX, float posicionY) {
        super(posicionX, posicionY, TAMANIO, TAMANIO, VIDA_MAXIMA);
    }

    // direccionX y direccionY valen -1, 0 o 1 según las teclas apretadas.
    public void actualizar(float delta, float direccionX, float direccionY, Mundo mundo) {

        tiempoHastaProximoAtaque = Math.max(0f, tiempoHastaProximoAtaque - delta);
        tiempoInvulnerable = Math.max(0f, tiempoInvulnerable - delta);
        tiempoAtacando = Math.max(0f, tiempoAtacando - delta);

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
        tiempoHastaProximoAtaque = getArma().getEnfriamiento();
        tiempoAtacando = DURACION_ATAQUE;
    }

    // Mientras dura el golpe o el disparo, la vista muestra la animación de ataque.
    public boolean estaAtacando() {
        return tiempoAtacando > 0f;
    }

    // De 0 (recién empieza el ataque) a 1 (termina).
    public float getProgresoAtaque() {
        return 1f - tiempoAtacando / DURACION_ATAQUE;
    }

    // El arma con la que pega ahora: la de la casilla elegida, o el puño si no hay ninguna.
    public Arma getArma() {
        if (casillaElegida == NINGUNA_CASILLA) {
            return Arma.PUNIO;
        }
        return casillas[casillaElegida];
    }

    // Guarda el arma en la primera casilla libre. Devuelve false si ya la tiene o no hay lugar.
    public boolean agregarArma(Arma arma) {

        for (int i = 0; i < CANTIDAD_CASILLAS; i++) {
            if (casillas[i] == arma) {
                return false;
            }
        }
        for (int i = 0; i < CANTIDAD_CASILLAS; i++) {
            if (casillas[i] == null) {
                casillas[i] = arma;
                return true;
            }
        }
        return false;
    }

    // Elegir la casilla que ya estaba elegida la suelta (vuelve al puño). Las vacías se ignoran.
    public void elegirCasilla(int casilla) {

        if (casillas[casilla] == null) {
            return;
        }
        casillaElegida = casillaElegida == casilla ? NINGUNA_CASILLA : casilla;
    }

    public boolean tieneArma(Arma arma) {
        for (Arma guardada : casillas) {
            if (guardada == arma) {
                return true;
            }
        }
        return false;
    }

    // Una casilla vacía vale null.
    public boolean hayCasillaLibre() {
        return tieneArma(null);
    }

    // Pone el arma nueva en la casilla elegida y devuelve la que estaba.
    public Arma cambiarArmaElegida(Arma nueva) {
        Arma anterior = casillas[casillaElegida];
        casillas[casillaElegida] = nueva;
        return anterior;
    }

    // Vacía la casilla elegida, vuelve al puño y devuelve el arma que había.
    public Arma soltarArma() {
        Arma soltada = casillas[casillaElegida];
        casillas[casillaElegida] = null;
        casillaElegida = NINGUNA_CASILLA;
        return soltada;
    }

    public Arma getArmaDeCasilla(int casilla) {
        return casillas[casilla];
    }

    public int getCasillaElegida() {
        return casillaElegida;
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

    // Al morir se pierde la plata y todas las armas.
    public void perderTodo() {
        plata = 0;
        for (int i = 0; i < CANTIDAD_CASILLAS; i++) {
            casillas[i] = null;
        }
        casillaElegida = NINGUNA_CASILLA;
    }

    public void sumarPlata(int cantidad) {
        plata += cantidad;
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

    public int getPlata() {
        return plata;
    }
}
