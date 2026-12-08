package com.sincodigos.modelo;

// Estados de la máquina de estados del enemigo.
// IDLE: pasea. CHASE: persigue al jugador. ATTACK: está al alcance y lo golpea.
public enum EstadoIA {
    IDLE,
    CHASE,
    ATTACK
}
