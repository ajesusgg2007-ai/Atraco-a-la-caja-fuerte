package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Parte común del SORDO y del MUDO: un reloj arriba y un panel en el centro.
 * Cada uno decide qué panel usa y qué mensaje pinta en él (BOARD o GOAL).
 */
public abstract class ClienteVisual extends ClienteBase {

    protected final PanelDatos panel;
    private final JLabel reloj = new JLabel("--:--", SwingConstants.CENTER);
    private final JLabel mensaje = new JLabel("Esperando jugadores...", SwingConstants.CENTER);
    private final JLabel ayuda = new JLabel("", SwingConstants.CENTER);
    private final String instrucciones;
    private final String instruccionesBoveda;

    /**
     * @param instrucciones       texto de ayuda para la caja fuerte simple
     * @param instruccionesBoveda texto de ayuda para la temática Bóveda
     * @param panel               panel central; debe entender los tableros/objetivos de ambas temáticas
     */
    protected ClienteVisual(Rol rol, String[] args, String instrucciones, String instruccionesBoveda,
                            PanelDatos panel) {
        super(rol, args);
        this.panel = panel;
        this.instrucciones = instrucciones;
        this.instruccionesBoveda = instruccionesBoveda;
        reloj.setFont(FUENTE_GRANDE);
        reloj.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mensaje.setFont(FUENTE_NORMAL);
        ayuda.setText(instrucciones);
        ayuda.setFont(FUENTE_NORMAL);
        ayuda.setForeground(Color.DARK_GRAY);

        javax.swing.JPanel textos = new javax.swing.JPanel(new BorderLayout());
        textos.add(reloj, BorderLayout.NORTH);
        textos.add(mensaje, BorderLayout.CENTER);
        textos.add(ayuda, BorderLayout.SOUTH);

        javax.swing.JPanel arriba = new javax.swing.JPanel(new BorderLayout(10, 0));
        arriba.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        arriba.add(Recursos.ficha(rol, 110), BorderLayout.WEST);
        arriba.add(textos, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        setSize(680, 820);
        setLocationRelativeTo(null);
    }

    /** Mensajes comunes (temática, tiempo, estado, fin). Las subclases tratan BOARD o GOAL. */
    protected void recibirComun(String tipo, String datos) {
        switch (tipo) {
            case Protocolo.THEME:
                setTitle("HANDSHAKE · " + getRol() + " · " + datos);
                ayuda.setText(Protocolo.TEMATICA_BOVEDA.equalsIgnoreCase(datos) ? instruccionesBoveda : instrucciones);
                break;
            case Protocolo.WAIT:
                mensaje.setText("Jugadores conectados: " + datos);
                break;
            case Protocolo.STARTED:
                reloj.setText(Protocolo.formatoTiempo(Integer.parseInt(datos)));
                mensaje.setText("¡En juego!");
                break;
            case Protocolo.TIME:
                int s = Integer.parseInt(datos);
                reloj.setText(Protocolo.formatoTiempo(s));
                reloj.setForeground(s <= 30 ? Color.RED : Color.BLACK);
                break;
            case Protocolo.STATE:
                if ("EN_JUEGO".equals(datos)) {
                    mensaje.setText("¡En juego!");
                } else if ("PAUSA".equals(datos)) {
                    mensaje.setText("PAUSA: se ha caído un jugador");
                } else if ("LISTOS".equals(datos)) {
                    mensaje.setText("Listos. Esperando a que el marcador empiece");
                    panel.setDatos("");
                }
                break;
            case Protocolo.END:
                String[] p = datos.split(" ");
                mensaje.setText(("WIN".equals(p[0]) ? "¡VICTORIA! " : "DERROTA · ")
                        + "Tiempo: " + Protocolo.formatoTiempo(Integer.parseInt(p[1])));
                break;
            default:
                break;
        }
    }
}
