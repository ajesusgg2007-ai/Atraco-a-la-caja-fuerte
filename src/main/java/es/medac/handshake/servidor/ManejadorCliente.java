package es.medac.handshake.servidor;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Atiende a un cliente conectado: lee sus mensajes y se los pasa a la Partida.
 * Hay un ManejadorCliente (un hilo) por cada cliente.
 */
public class ManejadorCliente extends Thread {

    private final Socket socket;
    private final Partida partida;
    private PrintWriter salida;

    public ManejadorCliente(Socket socket, Partida partida) {
        this.socket = socket;
        this.partida = partida;
        setDaemon(true);
    }

    @Override
    public void run() {
        Rol rol = null;
        try (socket;
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);

            // 1) El primer mensaje tiene que ser HELLO <ROL>
            String[] saludo = Protocolo.partir(entrada.readLine());
            if (!Protocolo.HELLO.equals(saludo[0])) {
                enviar(Protocolo.ERROR + " El primer mensaje debe ser HELLO <ROL>");
                return;
            }
            try {
                rol = Rol.valueOf(saludo[1].toUpperCase());
            } catch (IllegalArgumentException e) {
                enviar(Protocolo.ERROR + " Rol desconocido: " + saludo[1]);
                return;
            }
            String rechazo = partida.registrar(rol, this);
            if (rechazo != null) {
                enviar(Protocolo.ERROR + " " + rechazo);
                rol = null;
                return;
            }

            // 2) Resto de mensajes
            String linea;
            while ((linea = entrada.readLine()) != null) {
                if (!linea.isBlank()) {
                    partida.procesar(rol, linea);
                }
            }
        } catch (IOException e) {
            // el cliente se ha ido
        } finally {
            if (rol != null) {
                partida.desconectar(rol, this);
            }
        }
    }

    public synchronized void enviar(String mensaje) {
        if (salida != null) {
            salida.println(mensaje);
        }
    }
}
