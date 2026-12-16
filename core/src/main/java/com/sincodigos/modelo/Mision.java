package com.sincodigos.modelo;

// misión 1, "Plata para la base": juntar plata. se pide en el refugio
// hasta entonces es modo libre, y al cumplirla se vuelve a él
// solo cuenta la plata juntada después de aceptarla
public class Mision {
    public static final int PLATA_OBJETIVO = 160000;

    private boolean activa;
    private boolean completada;
    private int juntado;

    // una misión completada no se vuelve a aceptar
    public void activar() {
        if (!completada) {
            activa = true;
        }
    }

    // si te morís en el medio se pierde lo juntado y hay que pedirla de nuevo
    public void cancelar() {
        activa = false;
        juntado = 0;
    }

    public void terminar() {
        activa = false;
        completada = true;
    }

    public boolean estaCompletada() {
        return completada;
    }

    public void sumarPlata(int cantidad) {
        if (activa) {
            juntado += cantidad;
        }
    }

    public boolean estaActiva() {
        return activa;
    }

    // está en curso y ya llegó al objetivo
    public boolean estaCumplida() {
        return activa && juntado >= PLATA_OBJETIVO;
    }

    // lo que muestra el hud
    public String getTexto() {
        if (!activa) {
            return "Modo libre";
        }
        return "Mision: junta " + Pesos.formatear(juntado) + " / " + Pesos.formatear(PLATA_OBJETIVO);
    }
}
