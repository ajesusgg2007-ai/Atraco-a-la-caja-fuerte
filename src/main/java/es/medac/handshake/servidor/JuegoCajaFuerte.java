package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;

import java.util.Random;

/**
 * Temática: ATRACO A LA CAJA FUERTE.
 *
 * La caja tiene un código secreto de N cifras (0-9, N según los Ajustes) y un dial.
 * El CIEGO gira el dial (LEFT/RIGHT) y pulsa (PRESS) el número que marca.
 * Pulsar el número correcto avanza una cifra; pulsar otro es un FALLO (el progreso se conserva).
 *
 * Formatos (una línea):
 *   tablero (SORDO)  -> "dial;hechos;total;ultima"   p. ej. "7;2;4;IZQ"
 *                       ultima = - | IZQ | DER | OK | FALLO  (lo que acaban de hacer las manos del Ciego)
 *   objetivo (MUDO)  -> el código, p. ej. "4821"
 */
public class JuegoCajaFuerte implements Juego {

    private static final int NUMEROS_DIAL = 10;

    private final Random azar;
    private int longitud = Ajustes.POR_DEFECTO.cifras();
    private int[] codigo;
    private int dial;
    private int hechos;
    private String ultima;

    public JuegoCajaFuerte() {
        this(new Random());
    }

    /** Permite fijar la semilla en los tests. */
    JuegoCajaFuerte(Random azar) {
        this.azar = azar;
        reiniciar();
    }

    @Override
    public void ajustar(Ajustes ajustes) {
        longitud = ajustes.cifras();
        reiniciar();
    }

    @Override
    public void reiniciar() {
        codigo = new int[longitud];
        for (int i = 0; i < longitud; i++) {
            codigo[i] = azar.nextInt(NUMEROS_DIAL);
        }
        dial = azar.nextInt(NUMEROS_DIAL);
        hechos = 0;
        ultima = "-";
    }

    @Override
    public String tablero() {
        return dial + ";" + hechos + ";" + longitud + ";" + ultima;
    }

    @Override
    public String objetivo() {
        StringBuilder sb = new StringBuilder(longitud);
        for (int cifra : codigo) {
            sb.append(cifra);
        }
        return sb.toString();
    }

    @Override
    public Resultado aplicarAccion(String accion) {
        if (hechos == longitud) {
            return Resultado.NADA; // caja ya abierta
        }
        switch (accion.trim().toUpperCase()) {
            case "LEFT":
                dial = (dial + NUMEROS_DIAL - 1) % NUMEROS_DIAL;
                ultima = "IZQ";
                return Resultado.NADA;
            case "RIGHT":
                dial = (dial + 1) % NUMEROS_DIAL;
                ultima = "DER";
                return Resultado.NADA;
            case "PRESS":
                return pulsar();
            default:
                return Resultado.NADA;
        }
    }

    private Resultado pulsar() {
        if (dial != codigo[hechos]) {
            ultima = "FALLO";
            return Resultado.FALLO;
        }
        ultima = "OK";
        hechos++;
        return hechos == longitud ? Resultado.VICTORIA : Resultado.ACIERTO;
    }
}
