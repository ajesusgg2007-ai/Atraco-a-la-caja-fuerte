package es.medac.handshake.comun;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Conexión TCP de un cliente con el servidor.
 * Envía líneas de texto y avisa (en un hilo aparte) de cada línea recibida.
 */
public class Conexion {

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    private Conexion(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /**
     * Intenta conectar varias veces (útil si el cliente arranca antes que el servidor).
     */
    public static Conexion conectar(String host, int puerto, int intentos) throws IOException {
        IOException ultimo = null;
        for (int i = 0; i < intentos; i++) {
            try {
                return new Conexion(new Socket(host, puerto));
            } catch (IOException e) {
                ultimo = e;
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        throw ultimo != null ? ultimo : new IOException("No se pudo conectar");
    }

    public synchronized void enviar(String linea) {
        salida.println(linea);
    }

    /**
     * Lanza un hilo que lee líneas del servidor hasta que se cierra la conexión.
     *
     * @param alRecibir se llama con cada línea recibida
     * @param alCerrar  se llama una vez cuando se pierde la conexión
     */
    public void escuchar(Consumer<String> alRecibir, Runnable alCerrar) {
        Thread lector = new Thread(() -> {
            try {
                String linea;
                while ((linea = entrada.readLine()) != null) {
                    alRecibir.accept(linea);
                }
            } catch (IOException ignorada) {
                // conexión cerrada
            } finally {
                cerrar();
                alCerrar.run();
            }
        }, "lector-servidor");
        lector.setDaemon(true);
        lector.start();
    }

    public void cerrar() {
        try {
            socket.close();
        } catch (IOException ignorada) {
            // nada que hacer
        }
    }
}
