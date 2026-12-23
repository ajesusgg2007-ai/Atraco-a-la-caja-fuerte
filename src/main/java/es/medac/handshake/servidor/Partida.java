package es.medac.handshake.servidor;

import es.medac.handshake.comun.Ajustes;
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

    private final Juego juego;
    private final String tematica;
    private final Podio podio;
    private final Map<Rol, ManejadorCliente> clientes = new EnumMap<>(Rol.class);

    private Ajustes ajustes;
    private Estado estado = Estado.ESPERANDO_JUGADORES;
    private int restante;
    private int errores;
    private String equipo = "";
    private String ciclo = "";

    public Partida(Juego juego, String tematica, Ajustes ajustes, Podio podio) {
        this.juego = juego;
        this.tematica = tematica;
        this.ajustes = ajustes;
        this.restante = ajustes.segundos();
        this.podio = podio;
        juego.ajustar(ajustes);
    }

    // ------------------------------------------------------------------ conexiones

    /** Registra un cliente con su rol. Devuelve null si va bien o el motivo del rechazo. */
    public synchronized String registrar(Rol rol, ManejadorCliente cliente) {
        if (clientes.containsKey(rol)) {
            return "El rol " + rol + " ya está ocupado";
        }
        clientes.put(rol, cliente);
        cliente.enviar(Protocolo.WELCOME + " " + rol);
        cliente.enviar(Protocolo.THEME + " " + tematica); // todos: cada cliente elige sus paneles
        log(rol + " conectado");

        if (rol == Rol.MARCADOR) {
            cliente.enviar(Protocolo.STATE + " " + estado);
            cliente.enviar(Protocolo.CONFIG + " " + ajustes.aTexto());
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
            case Protocolo.CONFIG:
                if (rol != Rol.MARCADOR) {
                    enviarA(rol, Protocolo.ERROR + " Solo el MARCADOR puede cambiar los ajustes");
                } else if (hayPartidaEnCurso()) {
                    enviarA(rol, Protocolo.ERROR + " No se pueden cambiar los ajustes durante una partida");
                } else {
                    configurar(datos);
                }
                break;
            case Protocolo.CLEAR:
                if (rol != Rol.MARCADOR) {
                    enviarA(rol, Protocolo.ERROR + " Solo el MARCADOR puede vaciar el podio");
                } else if (hayPartidaEnCurso()) {
                    enviarA(rol, Protocolo.ERROR + " No se puede vaciar el podio durante una partida");
                } else {
                    vaciarPodio();
                }
                break;
            default:
                enviarA(rol, Protocolo.ERROR + " Mensaje desconocido: " + tipo);
        }
    }

    private boolean hayPartidaEnCurso() {
        return estado == Estado.EN_JUEGO || estado == Estado.PAUSA;
    }

    private void configurar(String datos) {
        try {
            ajustes = Ajustes.desde(datos);
        } catch (IllegalArgumentException e) {
            enviarA(Rol.MARCADOR, Protocolo.ERROR + " " + e.getMessage());
            return;
        }
        juego.ajustar(ajustes);
        restante = ajustes.segundos();
        log("Nuevos ajustes: " + ajustes.segundos() + " s, " + ajustes.cifras() + " cifras, -"
                + ajustes.penalizacion() + " s por error");
        enviarA(Rol.MARCADOR, Protocolo.CONFIG + " " + ajustes.aTexto());
    }

    private void vaciarPodio() {
        try {
            int borrados = podio.vaciar(tematica);
            log("Podio vaciado: " + borrados + " resultados borrados");
        } catch (SQLException e) {
            enviarA(Rol.MARCADOR, Protocolo.ERROR + " No se pudo vaciar el podio: " + e.getMessage());
            return;
        }
        enviarPodio();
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
        restante = ajustes.segundos();
        errores = 0;
        cambiarEstado(Estado.EN_JUEGO);
        difundir(Protocolo.STARTED + " " + ajustes.segundos());
        enviarInformacionDeRol(Rol.MUDO);
        enviarInformacionDeRol(Rol.SORDO);
        log("Empieza la partida del equipo " + equipo + " (" + ciclo + ")");
    }

    private void accion(String orden) {
        String objetivoAntes = juego.objetivo();
        Juego.Resultado resultado = juego.aplicarAccion(orden);
        switch (resultado) {
            case ACIERTO:
                enviarA(Rol.CIEGO, Protocolo.FEEDBACK + " OK");
                break;
            case FALLO:
                errores++;
                restante -= ajustes.penalizacion();
                enviarA(Rol.CIEGO, Protocolo.FEEDBACK + " FAIL");
                difundir(Protocolo.TIME + " " + Math.max(restante, 0));
                break;
            default:
                break;
        }
        enviarInformacionDeRol(Rol.SORDO);
        if (!juego.objetivo().equals(objetivoAntes)) {
            enviarInformacionDeRol(Rol.MUDO); // p. ej. la temática ha pasado de fase
        }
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
        restante = ajustes.segundos();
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
        int empleados = ajustes.segundos() - Math.max(restante, 0);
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
