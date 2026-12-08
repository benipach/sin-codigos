package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Base de todo lo que se mueve y tiene vida en el mundo (jugador y enemigos).
// Guarda posición, tamaño y vida, y sabe moverse chocando contra las paredes.
// No dibuja nada: de eso se encarga la vista.
public abstract class Entidad {
    protected float posicionX;
    protected float posicionY;
    protected final float ancho;
    protected final float alto;
    protected final int vidaMaxima;
    protected int vida;

    protected Entidad(float posicionX, float posicionY, float ancho, float alto, int vidaMaxima) {
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.ancho = ancho;
        this.alto = alto;
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
    }

    // Mueve primero en X y después en Y, por separado. Si en algún eje choca, deshace ese eje
    // y así el personaje "se desliza" por la pared en vez de quedar trabado.
    protected void moverConColisiones(float desplazamientoX, float desplazamientoY, Mundo mundo) {

        posicionX += desplazamientoX;
        if (mundo.hayColision(getLimites())) {
            posicionX -= desplazamientoX;
        }

        posicionY += desplazamientoY;
        if (mundo.hayColision(getLimites())) {
            posicionY -= desplazamientoY;
        }
    }

    // Distancia euclidiana entre los centros de las dos entidades.
    public float distanciaA(Entidad otra) {
        float diferenciaX = otra.getCentroX() - getCentroX();
        float diferenciaY = otra.getCentroY() - getCentroY();
        return (float) Math.sqrt(diferenciaX * diferenciaX + diferenciaY * diferenciaY);
    }

    public void recibirDanio(int cantidad) {
        vida = Math.max(0, vida - cantidad);
    }

    public void curarDelTodo() {
        vida = vidaMaxima;
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public Rectangle getLimites() {
        return new Rectangle(posicionX, posicionY, ancho, alto);
    }

    public void setPosicion(float x, float y) {
        posicionX = x;
        posicionY = y;
    }

    public float getPosicionX() {
        return posicionX;
    }

    public float getPosicionY() {
        return posicionY;
    }

    public float getCentroX() {
        return posicionX + ancho / 2f;
    }

    public float getCentroY() {
        return posicionY + alto / 2f;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }
}
