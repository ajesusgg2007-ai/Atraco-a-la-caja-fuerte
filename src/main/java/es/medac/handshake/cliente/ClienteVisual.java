package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Parte común del SORDO y del MUDO: un reloj arriba y una cuadrícula en el centro.
 * Cada uno decide qué mensaje pinta en la cuadrícula (BOARD o GOAL).
 */
public abstract class ClienteVisual extends ClienteBase {

    protected final PanelCuadricula cuadricula = new PanelCuadricula();
    private final JLabel reloj = new JLabel("--:--", SwingConstants.CENTER);
    private final JLabel mensaje = new JLabel("Esperando jugadores...", SwingConstants.CENTER);

    protected ClienteVisual(Rol rol, String[] args, String instrucciones) {
        super(rol, args);
        reloj.setFont(FUENTE_GRANDE);
        reloj.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        mensaje.setFont(FUENTE_NORMAL);
        JLabel ayuda = new JLabel(instrucciones, SwingConstants.CENTER);
        ayuda.setFont(FUENTE_NORMAL);
        ayuda.setForeground(Color.DARK_GRAY);

        javax.swing.JPanel arriba = new javax.swing.JPanel(new BorderLayout());
        arriba.add(reloj, BorderLayout.NORTH);
        arriba.add(mensaje, BorderLayout.CENTER);
        arriba.add(ayuda, BorderLayout.SOUTH);
        add(arriba, BorderLayout.NORTH);
        add(cuadricula, BorderLayout.CENTER);

        setSize(640, 760);
        setLocationRelativeTo(null);
    }

    /** Mensajes comunes (tiempo, estado, fin). Las subclases tratan BOARD o GOAL. */
    protected void recibirComun(String tipo, String datos) {
        switch (tipo) {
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
                    cuadricula.setDatos("");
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
