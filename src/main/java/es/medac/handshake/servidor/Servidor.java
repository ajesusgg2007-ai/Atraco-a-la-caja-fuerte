package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;
import es.medac.handshake.comun.Protocolo;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;

/**
 * Punto de entrada del servidor (el "árbitro" de la mesa).
 *
 * Argumentos (todos opcionales):
 *   1. puerto            (por defecto 5000)
 *   2. temática          (por defecto "Atraco" = caja fuerte y luego bóveda; también "CajaFuerte" o "Boveda" sueltas)
 *   3. duración en seg.  (por defecto 180)
 *   4. fichero de la BD  (por defecto podio.db)
 *
 * Ejemplo: java -cp handshake.jar es.medac.handshake.servidor.Servidor 5000 Cocina 240 podio.db
 */
public class Servidor {

    /** Elige el juego según la temática: "CajaFuerte", "Boveda" o, por defecto, "Atraco" (las dos seguidas). */
    private static Juego crearJuego(String tematica) {
        if (Protocolo.TEMATICA_CAJA.equalsIgnoreCase(tematica)) {
            return new JuegoCajaFuerte();
        }
        if (Protocolo.TEMATICA_BOVEDA.equalsIgnoreCase(tematica)) {
            return new JuegoBoveda();
        }
        return new JuegoEncadenado(new JuegoCajaFuerte(), new JuegoBoveda());
    }

    public static void main(String[] args) throws Exception {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : Protocolo.PUERTO_POR_DEFECTO;
        String tematica = args.length > 1 ? args[1] : Protocolo.TEMATICA_ATRACO;
        Ajustes ajustes = args.length > 2
                ? new Ajustes(Integer.parseInt(args[2]), Ajustes.POR_DEFECTO.cifras(), Ajustes.POR_DEFECTO.penalizacion())
                : Ajustes.POR_DEFECTO;
        String bd = args.length > 3 ? args[3] : "podio.db";

        Partida partida = new Partida(crearJuego(tematica), tematica, ajustes, new Podio(bd));

        // La "banana": un hilo que avisa a la partida cada segundo
        Thread temporizador = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
                partida.tick();
            }
        }, "temporizador");
        temporizador.setDaemon(true);
        temporizador.start();

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("[servidor] HANDSHAKE · temática '" + tematica + "' · " + ajustes.segundos() + " s · "
                    + ajustes.cifras() + " cifras · -" + ajustes.penalizacion() + " s/error · BD " + bd);
            System.out.println("[servidor] Escuchando en el puerto " + puerto + ". IPs de este equipo:");
            mostrarIps();
            while (true) {
                Socket socket = servidor.accept();
                new ManejadorCliente(socket, partida).start();
            }
        }
    }

    private static void mostrarIps() throws IOException {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp() || ni.isLoopback()) {
                continue;
            }
            for (InetAddress dir : Collections.list(ni.getInetAddresses())) {
                if (dir.getAddress().length == 4) { // solo IPv4
                    System.out.println("           " + dir.getHostAddress() + "  (" + ni.getDisplayName() + ")");
                }
            }
        }
    }
}
