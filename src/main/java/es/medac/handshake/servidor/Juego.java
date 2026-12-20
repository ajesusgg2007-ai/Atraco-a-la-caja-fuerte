package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;

/**
 * Lo que cambia de una temática a otra.
 *
 * Para crear vuestro juego (cirugía, cocina, caja fuerte...) implementad esta
 * interfaz en una clase nueva y usadla en Servidor.crearJuego().
 * El resto del servidor (conexiones, temporizador, podio) no hace falta tocarlo.
 */
public interface Juego {

    /** Resultado de una acción del Ciego. */
    enum Resultado {
        /** La acción no cuenta ni como acierto ni como error (p. ej. moverse). */
        NADA,
        /** Paso correcto hacia el objetivo. */
        ACIERTO,
        /** Error: el servidor resta tiempo de penalización. */
        FALLO,
        /** Objetivo completado: fin de la partida. */
        VICTORIA
    }

    /** Aplica los ajustes del Marcador que afecten a la temática (p. ej. nº de cifras). */
    default void ajustar(Ajustes ajustes) {
    }

    /** Prepara una partida nueva (nuevo objetivo, tablero limpio...). */
    void reiniciar();

    /** Lo que ve el SORDO. Una sola línea de texto, sin saltos de línea. */
    String tablero();

    /** Lo que sabe el MUDO. Una sola línea de texto, sin saltos de línea. */
    String objetivo();

    /** Aplica una orden enviada por el CIEGO (p. ej. "UP", "PRESS"). */
    Resultado aplicarAccion(String accion);
}
