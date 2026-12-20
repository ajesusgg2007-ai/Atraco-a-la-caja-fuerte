package es.medac.handshake.servidor;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Estado de la partida y reglas comunes a todas las temáticas.
 *
 * Diagrama de estados (ver README):
 *   ESPERANDO_JUGADORES -> LISTOS -> EN_JUEGO -> VICTORIA | DERROTA -> LISTOS ...
 *   EN_JUEGO -> PAUSA (se cae un jugador) -> EN_JUEGO (vuelve)
 *
 * Todos los métodos públicos son synchronized: los llaman a la vez los hilos de
 * cada cliente y el temporizador.
 */
public class Partida {

    public enum Estado {ESPERANDO_JUGADORES, LISTOS, EN_JUEGO, PAUSA, VICTORIA, DERROTA}

    private static final int PENALIZACION_SEGUNDOS = 10;

    private final Juego juego;
    private final String tematica;
    private final int duracion;
    private final Podio podio;
    private final Map<Rol, ManejadorCliente> clientes = new EnumMap<>(Rol.class);

    private Estado estado = Estado.ESPERANDO_JUGADORES;
    private int restante;
    private int errores;
    private String equipo = "";
    private String ciclo = "";

    public Partida(Juego juego, String tematica, int duracionSegundos, Podio podio) {
        this.juego = juego;
        this.tematica = tematica;
        this.duracion = duracionSegundos;
        this.restante = duracionSegundos;
        this.podio = podio;
    }

    // ------------------------------------------------------------------ conexiones

    /** Registra un cliente con su rol. Devuelve null si va bien o el motivo del rechazo. */
    public synchronized String registrar(Rol rol, ManejadorCliente cliente) {
        if (clientes.containsKey(rol)) {
            return "El rol " + rol + " ya está ocupado";
        }
        clientes.put(rol, cliente);
        cliente.enviar(Protocolo.WELCOME + " " + rol);
        log(rol + " conectado");

        if (rol == Rol.MARCADOR) {
            cliente.enviar(Protocolo.THEME + " " + tematica);
            cliente.enviar(Protocolo.STATE + " " + estado);
            cliente.enviar(Protocolo.WAIT + " " + jugadoresConectados() + "/3");
            enviarPodio();
            return null;
        }

        if (estado == Estado.PAUSA && jugadoresConectados() == 3) {
            // vuelve el jugador que faltaba: reanudamos
            cambiarEstado(Estado.EN_JUEGO);
            cliente.enviar(Protocolo.STARTED + " " + restante);
            enviarInformacionDeRol(rol);
        } else {
            actualizarEspera();
        }
        return null;
    }

    public synchronized void desconectar(Rol rol, ManejadorCliente cliente) {
        if (clientes.get(rol) != cliente) {
            return;
        }
        clientes.remove(rol);
        log(rol + " desconectado");
        if (rol.esJugador() && estado == Estado.EN_JUEGO) {
            cambiarEstado(Estado.PAUSA);
        } else {
            actualizarEspera();
        }
    }

    // ------------------------------------------------------------------ mensajes

    public synchronized void procesar(Rol rol, String linea) {
        String[] partes = Protocolo.partir(linea);
        String tipo = partes[0];
        String datos = partes[1];

        switch (tipo) {
            case Protocolo.ACTION:
                if (rol != Rol.CIEGO) {
                    enviarA(rol, Protocolo.ERROR + " Solo el CIEGO puede actuar");
                } else if (estado == Estado.EN_JUEGO) {
                    accion(datos);
                }
                break;
            case Protocolo.START:
                if (rol != Rol.MARCADOR) {
                    enviarA(rol, Protocolo.ERROR + " Solo el MARCADOR puede empezar la partida");
                } else {
                    empezar(datos);
                }
                break;
            case Protocolo.RESTART:
                if (rol != Rol.MARCADOR) {
                    enviarA(rol, Protocolo.ERROR + " Solo el MARCADOR puede reiniciar");
                } else {
                    reiniciar();
                }
                break;
            default:
                enviarA(rol, Protocolo.ERROR + " Mensaje desconocido: " + tipo);
        }
    }

    private void empezar(String datos) {
        if (estado != Estado.LISTOS) {
            enviarA(Rol.MARCADOR, Protocolo.ERROR + " No se puede empezar en estado " + estado);
            return;
        }
        String[] campos = datos.split(";", -1);
        equipo = Protocolo.limpiar(campos[0]);
        ciclo = campos.length > 1 ? Protocolo.limpiar(campos[1]) : "";
        if (equipo.isEmpty()) {
            enviarA(Rol.MARCADOR, Protocolo.ERROR + " Falta el nombre del equipo");
            return;
        }
        juego.reiniciar();
        restante = duracion;
        errores = 0;
        cambiarEstado(Estado.EN_JUEGO);
        difundir(Protocolo.STARTED + " " + duracion);
        enviarInformacionDeRol(Rol.MUDO);
        enviarInformacionDeRol(Rol.SORDO);
        log("Empieza la partida del equipo " + equipo + " (" + ciclo + ")");
    }

    private void accion(String orden) {
        Juego.Resultado resultado = juego.aplicarAccion(orden);
        switch (resultado) {
            case ACIERTO:
                enviarA(Rol.CIEGO, Protocolo.FEEDBACK + " OK");
                break;
            case FALLO:
                errores++;
                restante -= PENALIZACION_SEGUNDOS;
                enviarA(Rol.CIEGO, Protocolo.FEEDBACK + " FAIL");
                difundir(Protocolo.TIME + " " + Math.max(restante, 0));
                break;
            default:
                break;
        }
        enviarInformacionDeRol(Rol.SORDO);
        if (resultado == Juego.Resultado.VICTORIA) {
            enviarA(Rol.CIEGO, Protocolo.FEEDBACK + " OK");
            terminar(true);
        } else if (restante <= 0) {
            terminar(false);
        }
    }

    private void reiniciar() {
        if (estado == Estado.EN_JUEGO || estado == Estado.PAUSA) {
            log("Partida abortada por el marcador (no se guarda)");
        }
        estado = Estado.ESPERANDO_JUGADORES;
        restante = duracion;
        juego.reiniciar();
        actualizarEspera();
    }

    // ------------------------------------------------------------------ temporizador

    /** Lo llama el hilo temporizador una vez por segundo. */
    public synchronized void tick() {
        if (estado != Estado.EN_JUEGO) {
            return;
        }
        restante--;
        difundir(Protocolo.TIME + " " + Math.max(restante, 0));
        if (restante <= 0) {
            terminar(false);
        }
    }

    private void terminar(boolean victoria) {
        int empleados = duracion - Math.max(restante, 0);
        cambiarEstado(victoria ? Estado.VICTORIA : Estado.DERROTA);
        difundir(Protocolo.END + " " + (victoria ? "WIN" : "LOSE") + " " + empleados);
        try {
            podio.guardar(tematica, equipo, ciclo, empleados, errores, victoria);
        } catch (SQLException e) {
            log("No se pudo guardar el resultado: " + e.getMessage());
        }
        log("Fin: " + (victoria ? "VICTORIA" : "DERROTA") + " en " + Protocolo.formatoTiempo(empleados)
                + " con " + errores + " errores");
        enviarPodio();
    }

    // ------------------------------------------------------------------ utilidades

    /** Aquí está la asimetría de información: cada rol recibe SOLO lo suyo. */
    private void enviarInformacionDeRol(Rol rol) {
        if (rol == Rol.SORDO) {
            enviarA(Rol.SORDO, Protocolo.BOARD + " " + juego.tablero());
        } else if (rol == Rol.MUDO) {
            enviarA(Rol.MUDO, Protocolo.GOAL + " " + juego.objetivo());
        }
        // El CIEGO no recibe ni tablero ni objetivo.
    }

    private void actualizarEspera() {
        if (estado == Estado.ESPERANDO_JUGADORES || estado == Estado.LISTOS
                || estado == Estado.VICTORIA || estado == Estado.DERROTA) {
            Estado nuevo = jugadoresConectados() == 3 ? Estado.LISTOS : Estado.ESPERANDO_JUGADORES;
            // tras una partida terminada, se queda mostrando el resultado hasta RESTART
            if (estado != Estado.VICTORIA && estado != Estado.DERROTA) {
                estado = nuevo;
            }
        }
        difundir(Protocolo.WAIT + " " + jugadoresConectados() + "/3");
        difundir(Protocolo.STATE + " " + estado);
    }

    private void cambiarEstado(Estado nuevo) {
        estado = nuevo;
        difundir(Protocolo.STATE + " " + estado);
    }

    private int jugadoresConectados() {
        int n = 0;
        for (Rol r : clientes.keySet()) {
            if (r.esJugador()) {
                n++;
            }
        }
        return n;
    }

    private void enviarPodio() {
        StringJoiner sj = new StringJoiner("|");
        try {
            for (Podio.Entrada e : podio.top5(tematica)) {
                sj.add(e.posicion + ";" + e.equipo + ";" + e.ciclo + ";" + e.segundos + ";" + e.errores);
            }
        } catch (SQLException ex) {
            log("No se pudo leer el podio: " + ex.getMessage());
        }
        enviarA(Rol.MARCADOR, (Protocolo.PODIUM + " " + sj).trim());
    }

    private void enviarA(Rol rol, String mensaje) {
        ManejadorCliente c = clientes.get(rol);
        if (c != null) {
            c.enviar(mensaje);
        }
    }

    private void difundir(String mensaje) {
        for (ManejadorCliente c : clientes.values()) {
            c.enviar(mensaje);
        }
    }

    private static void log(String texto) {
        System.out.println("[servidor] " + texto);
    }
}
