package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;
import es.medac.handshake.servidor.Juego.Resultado;
import es.medac.handshake.servidor.JuegoBoveda.Fase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JuegoBovedaTest {

    private static final int CIFRAS = 4;

    private JuegoBoveda juego;

    @BeforeEach
    void preparar() {
        juego = new JuegoBoveda(new Random(42));
        juego.ajustar(new Ajustes(180, CIFRAS, 10));
    }

    // ------------------------------------------------------------------ ayudas (solo leen tablero/objetivo)

    private static String[] campos(String texto) {
        return texto.split("\\|");
    }

    private List<String> cables() {
        return Arrays.asList(campos(juego.tablero())[2].replace("*", "").split(","));
    }

    private List<String> ordenDeCorte() {
        return Arrays.asList(campos(juego.objetivo())[1].split(","));
    }

    private int cursor() {
        return Integer.parseInt(campos(juego.tablero())[1]);
    }

    /** Mueve el cursor a la posición pedida (cables o cerrojos). */
    private void irA(int posicion) {
        while (cursor() != posicion) {
            juego.aplicarAccion("RIGHT");
        }
    }

    private Resultado cortar(String color) {
        irA(cables().indexOf(color));
        return juego.aplicarAccion("PRESS");
    }

    private void superarCables() {
        for (String color : ordenDeCorte()) {
            assertEquals(Resultado.ACIERTO, cortar(color));
        }
    }

    private int dial() {
        return Integer.parseInt(campos(juego.tablero())[1].split(";")[0]);
    }

    private void superarDial() {
        String codigo = campos(juego.objetivo())[1];
        for (char c : codigo.toCharArray()) {
            while (dial() != c - '0') {
                juego.aplicarAccion("RIGHT");
            }
            assertEquals(Resultado.ACIERTO, juego.aplicarAccion("PRESS"));
        }
    }

    private void colocarCerrojos(String patron) {
        for (int i = 0; i < patron.length(); i++) {
            irA(i);
            juego.aplicarAccion(patron.charAt(i) == 'U' ? "UP" : "DOWN");
        }
    }

    // ------------------------------------------------------------------ tests

    @Test
    void empiezaEnLosCables() {
        assertEquals(Fase.CABLES, juego.fase());
        assertEquals(JuegoBoveda.NUM_CABLES, cables().size());
        assertEquals(JuegoBoveda.CABLES_A_CORTAR, ordenDeCorte().size());
        assertTrue(cables().containsAll(ordenDeCorte()));
    }

    @Test
    void cortarElCableEquivocadoEsFalloYNoLoCorta() {
        String malo = cables().stream().filter(c -> !c.equals(ordenDeCorte().get(0))).findFirst().orElseThrow();
        assertEquals(Resultado.FALLO, cortar(malo));
        assertFalse(juego.tablero().contains("*"));
        assertTrue(juego.tablero().endsWith("|FALLO"));
        assertEquals(Fase.CABLES, juego.fase());
    }

    @Test
    void cortarUnCableYaCortadoNoHaceNada() {
        String primero = ordenDeCorte().get(0);
        assertEquals(Resultado.ACIERTO, cortar(primero));
        assertEquals(Resultado.NADA, cortar(primero));
    }

    @Test
    void cortarEnOrdenPasaAlDialYCambiaElObjetivo() {
        superarCables();
        assertEquals(Fase.DIAL, juego.fase());
        assertTrue(juego.objetivo().matches("DIAL\\|\\d{" + CIFRAS + "}"));
        assertTrue(juego.tablero().startsWith("DIAL|"));
    }

    @Test
    void abrirLaCajaNoEsVictoriaSinoPasoACerrojos() {
        superarCables();
        superarDial(); // el último PRESS devuelve ACIERTO, no VICTORIA
        assertEquals(Fase.CERROJOS, juego.fase());
        assertTrue(juego.objetivo().matches("CERROJOS\\|[UD]{" + JuegoBoveda.NUM_CERROJOS + "}"));
    }

    @Test
    void patronIncorrectoEsFalloYElCorrectoEsVictoria() {
        superarCables();
        superarDial();
        String patron = campos(juego.objetivo())[1];
        assertNotEquals(patron, campos(juego.tablero())[2], "nunca empieza ya resuelto");
        assertEquals(Resultado.FALLO, juego.aplicarAccion("PRESS"));

        colocarCerrojos(patron);
        assertEquals(Resultado.VICTORIA, juego.aplicarAccion("PRESS"));
        assertEquals(Fase.ABIERTA, juego.fase());
        assertEquals(Resultado.NADA, juego.aplicarAccion("PRESS"));
    }

    @Test
    void ordenesDeOtraFaseNoHacenNada() {
        String antes = juego.tablero();
        assertEquals(Resultado.NADA, juego.aplicarAccion("UP"));
        assertEquals(Resultado.NADA, juego.aplicarAccion("DOWN"));
        assertEquals(antes, juego.tablero());
    }

    @Test
    void asimetriaDeInformacion() {
        // El Sordo ve los cables pero no cuáles ni en qué orden cortarlos.
        assertEquals(4, campos(juego.tablero()).length);
        assertFalse(juego.objetivo().contains(campos(juego.tablero())[1] + "|"));
        // Del dial, el Sordo no recibe el código (mismo formato que JuegoCajaFuerte).
        superarCables();
        assertFalse(juego.tablero().contains(campos(juego.objetivo())[1]));
    }

    @Test
    void reiniciarVuelveAlPrincipio() {
        superarCables();
        juego.reiniciar();
        assertEquals(Fase.CABLES, juego.fase());
        assertFalse(juego.tablero().contains("*"));
        assertTrue(juego.tablero().endsWith("|-"));
    }
}
