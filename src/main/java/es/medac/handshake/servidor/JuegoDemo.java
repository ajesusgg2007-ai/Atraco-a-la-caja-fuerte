package es.medac.handshake.servidor;

import java.util.Random;

/**
 * Juego de ejemplo: "Secuencia secreta".
 *
 * Cuadrícula de 5x5. Hay 4 casillas secretas numeradas del 1 al 4.
 * - El MUDO ve dónde están y en qué orden (pero no ve al Ciego).
 * - El SORDO ve la cuadrícula, el cursor del Ciego y las casillas ya activadas (pero no las secretas).
 * - El CIEGO mueve el cursor con las flechas y activa con ESPACIO.
 * Activar la casilla siguiente es un acierto; activar cualquier otra es un fallo.
 *
 * Formato de tablero y objetivo: filas separadas por '/', un carácter por casilla.
 *   '.' vacía   'C' cursor   'X' activada   '@' cursor sobre activada   '1'..'9' casilla secreta
 */
public class JuegoDemo implements Juego {

    private static final int TAM = 5;
    private static final int NUM_OBJETIVOS = 4;

    private final Random azar = new Random();
    private final int[][] objetivos = new int[NUM_OBJETIVOS][2];
    private final boolean[][] activadas = new boolean[TAM][TAM];
    private int cursorFila;
    private int cursorCol;
    private int siguiente;

    public JuegoDemo() {
        reiniciar();
    }

    @Override
    public void reiniciar() {
        for (boolean[] fila : activadas) {
            java.util.Arrays.fill(fila, false);
        }
        cursorFila = 0;
        cursorCol = 0;
        siguiente = 0;
        for (int i = 0; i < NUM_OBJETIVOS; i++) {
            int f;
            int c;
            do {
                f = azar.nextInt(TAM);
                c = azar.nextInt(TAM);
            } while ((f == 0 && c == 0) || ocupada(f, c, i));
            objetivos[i][0] = f;
            objetivos[i][1] = c;
        }
    }

    private boolean ocupada(int f, int c, int hasta) {
        for (int i = 0; i < hasta; i++) {
            if (objetivos[i][0] == f && objetivos[i][1] == c) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String tablero() {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < TAM; f++) {
            if (f > 0) {
                sb.append('/');
            }
            for (int c = 0; c < TAM; c++) {
                boolean cursor = f == cursorFila && c == cursorCol;
                if (cursor) {
                    sb.append(activadas[f][c] ? '@' : 'C');
                } else {
                    sb.append(activadas[f][c] ? 'X' : '.');
                }
            }
        }
        return sb.toString();
    }

    @Override
    public String objetivo() {
        char[][] celdas = new char[TAM][TAM];
        for (char[] fila : celdas) {
            java.util.Arrays.fill(fila, '.');
        }
        for (int i = 0; i < NUM_OBJETIVOS; i++) {
            celdas[objetivos[i][0]][objetivos[i][1]] = (char) ('1' + i);
        }
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < TAM; f++) {
            if (f > 0) {
                sb.append('/');
            }
            sb.append(celdas[f]);
        }
        return sb.toString();
    }

    @Override
    public Resultado aplicarAccion(String accion) {
        switch (accion.trim().toUpperCase()) {
            case "UP":
                cursorFila = Math.max(0, cursorFila - 1);
                return Resultado.NADA;
            case "DOWN":
                cursorFila = Math.min(TAM - 1, cursorFila + 1);
                return Resultado.NADA;
            case "LEFT":
                cursorCol = Math.max(0, cursorCol - 1);
                return Resultado.NADA;
            case "RIGHT":
                cursorCol = Math.min(TAM - 1, cursorCol + 1);
                return Resultado.NADA;
            case "PRESS":
                return activar();
            default:
                return Resultado.NADA;
        }
    }

    private Resultado activar() {
        if (activadas[cursorFila][cursorCol]) {
            return Resultado.NADA; // ya estaba activada: no penaliza
        }
        int[] buscada = objetivos[siguiente];
        if (buscada[0] == cursorFila && buscada[1] == cursorCol) {
            activadas[cursorFila][cursorCol] = true;
            siguiente++;
            return siguiente == NUM_OBJETIVOS ? Resultado.VICTORIA : Resultado.ACIERTO;
        }
        return Resultado.FALLO;
    }
}
