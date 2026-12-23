package es.medac.handshake.servidor;

import es.medac.handshake.servidor.Juego.Resultado;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JuegoEncadenadoTest {

    /** Minijuego de prueba: se gana con "WIN", falla con "BAD". */
    private static final class Falso implements Juego {
        private final String nombre;
        int reinicios;

        Falso(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public void reiniciar() {
            reinicios++;
        }

        @Override
        public String tablero() {
            return "T-" + nombre;
        }

        @Override
        public String objetivo() {
            return "O-" + nombre;
        }

        @Override
        public Resultado aplicarAccion(String accion) {
            switch (accion) {
                case "WIN":
                    return Resultado.VICTORIA;
                case "BAD":
                    return Resultado.FALLO;
                default:
                    return Resultado.NADA;
            }
        }
    }

    private final Falso caja = new Falso("caja");
    private final Falso boveda = new Falso("boveda");
    private final JuegoEncadenado juego = new JuegoEncadenado(caja, boveda);

    @Test
    void empiezaPorElPrimero() {
        assertEquals(0, juego.actual());
        assertEquals("T-caja", juego.tablero());
        assertEquals("O-caja", juego.objetivo());
    }

    @Test
    void ganarElPrimeroEsAciertoYPasaAlSegundo() {
        assertEquals(Resultado.ACIERTO, juego.aplicarAccion("WIN"));
        assertEquals(1, juego.actual());
        assertEquals("T-boveda", juego.tablero());
        assertEquals("O-boveda", juego.objetivo());
    }

    @Test
    void soloGanarElUltimoEsVictoria() {
        juego.aplicarAccion("WIN");
        assertEquals(Resultado.VICTORIA, juego.aplicarAccion("WIN"));
    }

    @Test
    void losFallosYMovimientosPasanTalCual() {
        assertEquals(Resultado.FALLO, juego.aplicarAccion("BAD"));
        assertEquals(Resultado.NADA, juego.aplicarAccion("LEFT"));
        assertEquals(0, juego.actual());
    }

    @Test
    void reiniciarVuelveAlPrimeroYReiniciaTodos() {
        juego.aplicarAccion("WIN");
        juego.reiniciar();
        assertEquals(0, juego.actual());
        assertEquals(1, caja.reinicios);
        assertEquals(1, boveda.reinicios);
    }

    @Test
    void conLosJuegosRealesTrasLaCajaVienenLosCables() {
        JuegoEncadenado atraco = new JuegoEncadenado(
                new JuegoCajaFuerte(new Random(7)), new JuegoBoveda(new Random(7)));
        String codigo = atraco.objetivo();
        Resultado ultimo = Resultado.NADA;
        for (char c : codigo.toCharArray()) {
            while (Integer.parseInt(atraco.tablero().split(";")[0]) != c - '0') {
                atraco.aplicarAccion("RIGHT");
            }
            ultimo = atraco.aplicarAccion("PRESS");
        }
        assertEquals(Resultado.ACIERTO, ultimo, "abrir la caja no termina la partida");
        assertTrue(atraco.tablero().startsWith("CABLES|"));
        assertTrue(atraco.objetivo().startsWith("CABLES|"));
    }
}
