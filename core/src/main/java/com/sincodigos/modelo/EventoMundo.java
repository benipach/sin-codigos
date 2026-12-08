package com.sincodigos.modelo;

// Cosas que pasan dentro del mundo y que la pantalla quiere saber (para reproducir sonidos, por ejemplo).
// El modelo no sabe nada de audio: solo avisa qué ocurrió.
public enum EventoMundo {
    ITEM_RECOGIDO,
    PUERTA_ABIERTA,
    ATAQUE,
    DISPARO,
    MISION_COMPLETADA,
    ENEMIGO_DERROTADO,
    DANIO_RECIBIDO
}
