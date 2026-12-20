package es.medac.handshake.servidor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda los resultados de los equipos visitantes en una base de datos SQLite
 * (un fichero, por defecto podio.db) y calcula el podio de los 5 mejores tiempos.
 *
 * Solo cuentan para el podio las partidas ganadas. A igual tiempo, gana quien tuvo menos errores.
 */
public class Podio {

    /** Una fila del podio. */
    public static final class Entrada {
        public final int posicion;
        public final String equipo;
        public final String ciclo;
        public final int segundos;
        public final int errores;

        Entrada(int posicion, String equipo, String ciclo, int segundos, int errores) {
            this.posicion = posicion;
            this.equipo = equipo;
            this.ciclo = ciclo;
            this.segundos = segundos;
            this.errores = errores;
        }
    }

    private static final String CREAR_TABLA = """
            CREATE TABLE IF NOT EXISTS resultados (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                tematica  TEXT    NOT NULL,
                equipo    TEXT    NOT NULL,
                ciclo     TEXT    NOT NULL,
                segundos  INTEGER NOT NULL,
                errores   INTEGER NOT NULL,
                victoria  INTEGER NOT NULL,
                fecha     TEXT    NOT NULL
            )""";

    private static final String INSERTAR = """
            INSERT INTO resultados (tematica, equipo, ciclo, segundos, errores, victoria, fecha)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private static final String TOP5 = """
            SELECT equipo, ciclo, segundos, errores
            FROM resultados
            WHERE tematica = ? AND victoria = 1
            ORDER BY segundos ASC, errores ASC, id ASC
            LIMIT 5""";

    private static final String VACIAR = "DELETE FROM resultados WHERE tematica = ?";

    private final String url;

    public Podio(String rutaFichero) throws SQLException {
        this.url = "jdbc:sqlite:" + rutaFichero;
        try (Connection con = DriverManager.getConnection(url); Statement st = con.createStatement()) {
            st.execute(CREAR_TABLA);
        }
    }

    public synchronized void guardar(String tematica, String equipo, String ciclo,
                                     int segundos, int errores, boolean victoria) throws SQLException {
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(INSERTAR)) {
            ps.setString(1, tematica);
            ps.setString(2, equipo);
            ps.setString(3, ciclo);
            ps.setInt(4, segundos);
            ps.setInt(5, errores);
            ps.setInt(6, victoria ? 1 : 0);
            ps.setString(7, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            ps.executeUpdate();
        }
    }

    /** Borra todos los resultados de la temática. Devuelve cuántas filas se han borrado. */
    public synchronized int vaciar(String tematica) throws SQLException {
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(VACIAR)) {
            ps.setString(1, tematica);
            return ps.executeUpdate();
        }
    }

    public synchronized List<Entrada> top5(String tematica) throws SQLException {
        List<Entrada> lista = new ArrayList<>();
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(TOP5)) {
            ps.setString(1, tematica);
            try (ResultSet rs = ps.executeQuery()) {
                int pos = 1;
                while (rs.next()) {
                    lista.add(new Entrada(pos++, rs.getString("equipo"), rs.getString("ciclo"),
                            rs.getInt("segundos"), rs.getInt("errores")));
                }
            }
        }
        return lista;
    }
}
