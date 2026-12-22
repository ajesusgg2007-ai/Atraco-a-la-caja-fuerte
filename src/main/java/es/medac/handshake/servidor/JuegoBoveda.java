package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Temática: LA BÓVEDA. Atraco en tres fases que se juegan en orden.
 *
 *  1. CABLES   · La alarma tiene 5 cables de colores en posiciones barajadas. Hay que cortar 3 en un
 *                orden concreto. El Ciego elige cable (LEFT/RIGHT) y corta (PRESS).
 *                Cortar uno equivocado es FALLO (el cable no se corta).
 *  2. DIAL     · La caja fuerte de siempre (se reutiliza {@link JuegoCajaFuerte}).
 *  3. CERROJOS · 4 pestillos arriba/abajo. El Ciego elige pestillo (LEFT/RIGHT), lo mueve (UP/DOWN)
 *                y gira el volante (PRESS): si el patrón es el correcto, VICTORIA; si no, FALLO.
 *
 * Terminar una fase es un ACIERTO. Las órdenes que no tienen sentido en la fase actual no hacen nada.
 *
 * Formatos (una línea, "FASE|datos"):
 *   tablero (SORDO)
 *     CABLES|cursor|ROJO,AZUL*,VERDE,NEGRO,BLANCO|ultima   (* = cable ya cortado)
 *     DIAL|dial;hechos;total;ultima                         (igual que JuegoCajaFuerte)
 *     CERROJOS|cursor|UDDU|ultima                           (U = arriba, D = abajo)
 *     ABIERTA
 *     ultima = - | IZQ | DER | SUBE | BAJA | OK | FALLO
 *   objetivo (MUDO)
 *     CABLES|AZUL,ROJO,VERDE      (colores a cortar, en orden)
 *     DIAL|4821                   (el código)
 *     CERROJOS|DUUD               (patrón que abre la puerta)
 *     ABIERTA
 */
public class JuegoBoveda implements Juego {

    public enum Fase {CABLES, DIAL, CERROJOS, ABIERTA}

    static final String[] COLORES = {"ROJO", "AZUL", "VERDE", "AMARILLO", "BLANCO", "NEGRO"};
    static final int NUM_CABLES = 5;
    static final int CABLES_A_CORTAR = 3;
    static final int NUM_CERROJOS = 4;

    private final Random azar;
    private final JuegoCajaFuerte caja;

    private Fase fase;
    private int cursor;
    private String ultima;

    private String[] cables;
    private boolean[] cortado;
    private String[] ordenCorte;
    private int cortados;

    private boolean[] arriba;
    private boolean[] patron;

    public JuegoBoveda() {
        this(new Random());
    }

    /** Permite fijar la semilla en los tests. */
    JuegoBoveda(Random azar) {
        this.azar = azar;
        this.caja = new JuegoCajaFuerte(azar);
        reiniciar();
    }

    @Override
    public void ajustar(Ajustes ajustes) {
        caja.ajustar(ajustes); // las "cifras" de los Ajustes son las del dial
        reiniciar();
    }

    @Override
    public void reiniciar() {
        fase = Fase.CABLES;
        cursor = 0;
        ultima = "-";

        List<String> colores = new ArrayList<>(Arrays.asList(COLORES));
        Collections.shuffle(colores, azar);
        cables = colores.subList(0, NUM_CABLES).toArray(new String[0]);
        cortado = new boolean[NUM_CABLES];
        List<String> aCortar = new ArrayList<>(Arrays.asList(cables));
        Collections.shuffle(aCortar, azar);
        ordenCorte = aCortar.subList(0, CABLES_A_CORTAR).toArray(new String[0]);
        cortados = 0;

        caja.reiniciar();

        patron = new boolean[NUM_CERROJOS];
        arriba = new boolean[NUM_CERROJOS];
        for (int i = 0; i < NUM_CERROJOS; i++) {
            patron[i] = azar.nextBoolean();
            arriba[i] = azar.nextBoolean();
        }
        if (Arrays.equals(patron, arriba)) {
            arriba[azar.nextInt(NUM_CERROJOS)] ^= true; // que no empiece ya resuelto
        }
    }

    @Override
    public String tablero() {
        switch (fase) {
            case CABLES:
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < NUM_CABLES; i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(cables[i]).append(cortado[i] ? "*" : "");
                }
                return "CABLES|" + cursor + "|" + sb + "|" + ultima;
            case DIAL:
                return "DIAL|" + caja.tablero();
            case CERROJOS:
                return "CERROJOS|" + cursor + "|" + patronATexto(arriba) + "|" + ultima;
            default:
                return "ABIERTA";
        }
    }

    @Override
    public String objetivo() {
        switch (fase) {
            case CABLES:
                return "CABLES|" + String.join(",", ordenCorte);
            case DIAL:
                return "DIAL|" + caja.objetivo();
            case CERROJOS:
                return "CERROJOS|" + patronATexto(patron);
            default:
                return "ABIERTA";
        }
    }

    @Override
    public Resultado aplicarAccion(String accion) {
        String orden = accion.trim().toUpperCase();
        switch (fase) {
            case CABLES:
                return accionCables(orden);
            case DIAL:
                Resultado r = caja.aplicarAccion(orden);
                if (r == Resultado.VICTORIA) {
                    pasarA(Fase.CERROJOS);
                    return Resultado.ACIERTO; // la caja abierta solo es la fase 2
                }
                return r;
            case CERROJOS:
                return accionCerrojos(orden);
            default:
                return Resultado.NADA; // bóveda ya abierta
        }
    }

    Fase fase() {
        return fase;
    }

    // ------------------------------------------------------------------ fases

    private Resultado accionCables(String orden) {
        switch (orden) {
            case "LEFT":
                cursor = (cursor + NUM_CABLES - 1) % NUM_CABLES;
                ultima = "IZQ";
                return Resultado.NADA;
            case "RIGHT":
                cursor = (cursor + 1) % NUM_CABLES;
                ultima = "DER";
                return Resultado.NADA;
            case "PRESS":
                if (cortado[cursor]) {
                    return Resultado.NADA; // ya estaba cortado
                }
                if (!cables[cursor].equals(ordenCorte[cortados])) {
                    ultima = "FALLO";
                    return Resultado.FALLO;
                }
                cortado[cursor] = true;
                cortados++;
                ultima = "OK";
                if (cortados == CABLES_A_CORTAR) {
                    pasarA(Fase.DIAL);
                }
                return Resultado.ACIERTO;
            default:
                return Resultado.NADA;
        }
    }

    private Resultado accionCerrojos(String orden) {
        switch (orden) {
            case "LEFT":
                cursor = (cursor + NUM_CERROJOS - 1) % NUM_CERROJOS;
                ultima = "IZQ";
                return Resultado.NADA;
            case "RIGHT":
                cursor = (cursor + 1) % NUM_CERROJOS;
                ultima = "DER";
                return Resultado.NADA;
            case "UP":
                arriba[cursor] = true;
                ultima = "SUBE";
                return Resultado.NADA;
            case "DOWN":
                arriba[cursor] = false;
                ultima = "BAJA";
                return Resultado.NADA;
            case "PRESS":
                if (!Arrays.equals(arriba, patron)) {
                    ultima = "FALLO";
                    return Resultado.FALLO;
                }
                pasarA(Fase.ABIERTA);
                return Resultado.VICTORIA;
            default:
                return Resultado.NADA;
        }
    }

    private void pasarA(Fase nueva) {
        fase = nueva;
        cursor = 0;
        ultima = "-";
    }

    private static String patronATexto(boolean[] p) {
        StringBuilder sb = new StringBuilder(p.length);
        for (boolean b : p) {
            sb.append(b ? 'U' : 'D');
        }
        return sb.toString();
    }
}
