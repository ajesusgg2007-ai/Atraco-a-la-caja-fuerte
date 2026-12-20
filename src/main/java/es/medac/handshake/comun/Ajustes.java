package es.medac.handshake.comun;

/**
 * Ajustes de la partida que el MARCADOR puede cambiar entre partidas.
 * Viajan por la red como "segundos;cifras;penalizacion", p. ej. "180;4;10".
 */
public record Ajustes(int segundos, int cifras, int penalizacion) {

    public static final int MIN_SEGUNDOS = 30;
    public static final int MAX_SEGUNDOS = 600;
    public static final int MIN_CIFRAS = 3;
    public static final int MAX_CIFRAS = 6;
    public static final int MIN_PENALIZACION = 0;
    public static final int MAX_PENALIZACION = 60;

    public static final Ajustes POR_DEFECTO = new Ajustes(180, 4, 10);

    public Ajustes {
        comprobar("Duración", segundos, MIN_SEGUNDOS, MAX_SEGUNDOS);
        comprobar("Cifras", cifras, MIN_CIFRAS, MAX_CIFRAS);
        comprobar("Penalización", penalizacion, MIN_PENALIZACION, MAX_PENALIZACION);
    }

    /** "180;4;10" -> Ajustes. Lanza IllegalArgumentException si el texto o algún valor no es válido. */
    public static Ajustes desde(String texto) {
        String[] p = texto == null ? new String[0] : texto.trim().split(";");
        if (p.length != 3) {
            throw new IllegalArgumentException("Formato de ajustes: segundos;cifras;penalizacion");
        }
        try {
            return new Ajustes(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()),
                    Integer.parseInt(p[2].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los ajustes deben ser números enteros");
        }
    }

    /** Formato del protocolo: "180;4;10". */
    public String aTexto() {
        return segundos + ";" + cifras + ";" + penalizacion;
    }

    private static void comprobar(String nombre, int valor, int min, int max) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(nombre + " debe estar entre " + min + " y " + max);
        }
    }
}
