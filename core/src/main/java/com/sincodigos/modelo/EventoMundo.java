package com.sincodigos.modelo;

// cosas que pasan en el mundo y que la pantalla necesita saber (para los sonidos, por ejemplo)
// el modelo no sabe nada de audio, solo avisa qué pasó
public enum EventoMundo {
    ITEM_RECOGIDO,
    PUERTA_ABIERTA,
    ATAQUE,
    DISPARO,
    MISION_COMPLETADA,
    ENEMIGO_DERROTADO,
    DANIO_RECIBIDO
}
