package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;
import es.medac.handshake.servidor.Juego.Resultado;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JuegoCajaFuerteTest {

    private static final int CIFRAS = Ajustes.POR_DEFECTO.cifras();

    private final JuegoCajaFuerte juego = new JuegoCajaFuerte(new Random(42));

    private int dial() {
        return Integer.parseInt(juego.tablero().split(";")[0]);
    }

    private int hechos() {
        return Integer.parseInt(juego.tablero().split(";")[1]);
    }

    /** Gira a la derecha hasta que el dial marque el número pedido. */
    private void girarHasta(int numero) {
        while (dial() != numero) {
            assertEquals(Resultado.NADA, juego.aplicarAccion("RIGHT"));
        }
    }

    private int cifra(int i) {
        return juego.objetivo().charAt(i) - '0';
    }

    @Test
    void elDialDaLaVuelta() {
        girarHasta(9);
        juego.aplicarAccion("RIGHT");
        assertEquals(0, dial());
        juego.aplicarAccion("LEFT");
        assertEquals(9, dial());
        assertTrue(juego.tablero().endsWith(";IZQ"));
    }

    @Test
    void cuatroAciertosAbrenLaCaja() {
        for (int i = 0; i < CIFRAS - 1; i++) {
            girarHasta(cifra(i));
            assertEquals(Resultado.ACIERTO, juego.aplicarAccion("PRESS"));
        }
        girarHasta(cifra(CIFRAS - 1));
        assertEquals(Resultado.VICTORIA, juego.aplicarAccion("PRESS"));
        assertEquals(Resultado.NADA, juego.aplicarAccion("PRESS"));
    }

    @Test
    void unFalloNoBorraElProgreso() {
        girarHasta(cifra(0));
        juego.aplicarAccion("PRESS");
        girarHasta((cifra(1) + 1) % 10);
        assertEquals(Resultado.FALLO, juego.aplicarAccion("PRESS"));
        assertEquals(1, hechos());
        assertTrue(juego.tablero().endsWith(";FALLO"));
    }

    @Test
    void ordenDesconocidaNoHaceNada() {
        String antes = juego.tablero();
        assertEquals(Resultado.NADA, juego.aplicarAccion("UP"));
        assertEquals(antes, juego.tablero());
    }

    @Test
    void reiniciarEmpiezaDeCero() {
        girarHasta(cifra(0));
        juego.aplicarAccion("PRESS");
        juego.reiniciar();
        assertEquals(0, hechos());
        assertTrue(juego.tablero().endsWith(";-"));
    }

    @Test
    void asimetriaDeInformacion() {
        // El tablero solo lleva dial;hechos;total;ultima: ningún campo es el código.
        assertEquals(4, juego.tablero().split(";").length);
        assertFalse(juego.tablero().contains(juego.objetivo()));
        // El objetivo es solo el código: 4 cifras, sin separadores ni progreso.
        assertTrue(juego.objetivo().matches("\\d{" + CIFRAS + "}"));
    }

    @Test
    void ajustarCambiaElNumeroDeCifras() {
        juego.ajustar(new Ajustes(120, 6, 15));
        assertTrue(juego.objetivo().matches("\\d{6}"));
        assertEquals("6", juego.tablero().split(";")[2]);
        for (int i = 0; i < 5; i++) {
            girarHasta(cifra(i));
            assertEquals(Resultado.ACIERTO, juego.aplicarAccion("PRESS"));
        }
        girarHasta(cifra(5));
        assertEquals(Resultado.VICTORIA, juego.aplicarAccion("PRESS"));
    }
}
