package com.sincodigos.modelo;

// La misión 1, "Plata para la base": juntar plata. Se recibe en el refugio; hasta entonces
// se está en modo libre, y al cumplirla se vuelve a él. Solo cuenta la plata juntada
// después de aceptarla.
public class Mision {
    public static final int PLATA_OBJETIVO = 160000;

    private boolean activa;
    private boolean completada;
    private int juntado;

    // Una misión ya completada no se puede volver a aceptar.
    public void activar() {
        if (!completada) {
            activa = true;
        }
    }

    // Si se muere en medio de la misión, se pierde lo juntado y hay que volver a pedirla.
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

    // Está en curso y ya se llegó al objetivo.
    public boolean estaCumplida() {
        return activa && juntado >= PLATA_OBJETIVO;
    }

    // Lo que muestra el HUD.
    public String getTexto() {
        if (!activa) {
            return "Modo libre";
        }
        return "Mision: junta " + Pesos.formatear(juntado) + " / " + Pesos.formatear(PLATA_OBJETIVO);
    }
}
