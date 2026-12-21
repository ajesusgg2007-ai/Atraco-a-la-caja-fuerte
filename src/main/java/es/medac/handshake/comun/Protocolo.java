package es.medac.handshake.comun;

/**
 * Protocolo de HANDSHAKE: mensajes de texto, una línea por mensaje.
 * Formato: TIPO [datos]. Ejemplo: "ACTION UP", "TIME 97".
 *
 * La tabla completa de mensajes está en el README.
 */
public final class Protocolo {

    public static final int PUERTO_POR_DEFECTO = 5000;

    /** Solo la caja fuerte simple (un dial). */
    public static final String TEMATICA_CAJA = "CajaFuerte";
    /** Solo la bóveda en 3 fases (cables, dial, cerrojos). */
    public static final String TEMATICA_BOVEDA = "Boveda";
    /** Atraco completo (por defecto): la caja fuerte y, al abrirla, la bóveda, en una sola partida. */
    public static final String TEMATICA_ATRACO = "Atraco";

    /** true si en la temática el Ciego puede necesitar ↑/↓ (alguna fase de la bóveda). */
    public static boolean tieneFases(String tematica) {
        return TEMATICA_BOVEDA.equalsIgnoreCase(tematica) || TEMATICA_ATRACO.equalsIgnoreCase(tematica);
    }

    /** Roles posibles. Los tres primeros son los jugadores; MARCADOR lo maneja el grupo en la mesa. */
    public enum Rol {
        CIEGO, SORDO, MUDO, MARCADOR;

        public boolean esJugador() {
            return this != MARCADOR;
        }
    }

    // ---- Cliente -> Servidor ----
    public static final String HELLO = "HELLO";       // HELLO <ROL>
    public static final String ACTION = "ACTION";     // ACTION <orden>          (solo CIEGO)
    public static final String START = "START";       // START <equipo>;<ciclo>  (solo MARCADOR)
    public static final String RESTART = "RESTART";   // RESTART                 (solo MARCADOR)
    public static final String CLEAR = "CLEAR";       // CLEAR                   (solo MARCADOR) vacía el podio
    public static final String CONFIG = "CONFIG";     // CONFIG <seg>;<cifras>;<penalización>  (MARCADOR <-> servidor)

    // ---- Servidor -> Cliente ----
    public static final String WELCOME = "WELCOME";   // WELCOME <ROL>
    public static final String ERROR = "ERROR";       // ERROR <motivo>
    public static final String WAIT = "WAIT";         // WAIT <n>/3
    public static final String STATE = "STATE";       // STATE <estado de la partida>
    public static final String THEME = "THEME";       // THEME <temática>        (a todos, al conectar)
    public static final String STARTED = "STARTED";   // STARTED <segundos>
    public static final String TIME = "TIME";         // TIME <segundos restantes>
    public static final String BOARD = "BOARD";       // BOARD <tablero>         (solo SORDO)
    public static final String GOAL = "GOAL";         // GOAL <objetivo>         (solo MUDO)
    public static final String FEEDBACK = "FEEDBACK"; // FEEDBACK OK|FAIL        (solo CIEGO)
    public static final String END = "END";           // END WIN|LOSE <segundos empleados>
    public static final String PODIUM = "PODIUM";     // PODIUM pos;equipo;ciclo;segundos;errores|...  (solo MARCADOR)

    private Protocolo() {
    }

    /** Separa una línea en {tipo, datos}. Los datos pueden ser "" si no hay. */
    public static String[] partir(String linea) {
        String limpia = linea == null ? "" : linea.trim();
        int espacio = limpia.indexOf(' ');
        if (espacio < 0) {
            return new String[]{limpia.toUpperCase(), ""};
        }
        return new String[]{limpia.substring(0, espacio).toUpperCase(), limpia.substring(espacio + 1).trim()};
    }

    /** Quita los caracteres que romperían el protocolo (separadores y saltos de línea). */
    public static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("[;|\\r\\n]", " ").trim();
    }

    /** 125 -> "2:05" */
    public static String formatoTiempo(int segundos) {
        int s = Math.max(segundos, 0);
        return String.format("%d:%02d", s / 60, s % 60);
    }
}
