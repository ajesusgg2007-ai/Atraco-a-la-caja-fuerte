package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;

import java.util.List;

/**
 * Varios minijuegos seguidos en una sola partida (temática "Atraco": caja fuerte y luego bóveda).
 *
 * Al ganar un minijuego empieza el siguiente en el acto, con el mismo reloj: esa victoria cuenta
 * como ACIERTO y solo la del último es VICTORIA. Tablero y objetivo son los del minijuego en curso,
 * así que los paneles de los clientes no necesitan saber que van encadenados.
 */
public class JuegoEncadenado implements Juego {

    private final List<Juego> juegos;
    private int actual;

    public JuegoEncadenado(Juego... juegos) {
        if (juegos.length == 0) {
            throw new IllegalArgumentException("Hace falta al menos un juego");
        }
        this.juegos = List.of(juegos);
    }

    /** Posición (0, 1...) del minijuego en curso. */
    public int actual() {
        return actual;
    }

    @Override
    public void ajustar(Ajustes ajustes) {
        for (Juego j : juegos) {
            j.ajustar(ajustes);
        }
        actual = 0;
    }

    @Override
    public void reiniciar() {
        for (Juego j : juegos) {
            j.reiniciar();
        }
        actual = 0;
    }

    @Override
    public String tablero() {
        return juegos.get(actual).tablero();
    }

    @Override
    public String objetivo() {
        return juegos.get(actual).objetivo();
    }

    @Override
    public Resultado aplicarAccion(String accion) {
        Resultado r = juegos.get(actual).aplicarAccion(accion);
        if (r == Resultado.VICTORIA && actual < juegos.size() - 1) {
            actual++;
            return Resultado.ACIERTO;
        }
        return r;
    }
}
