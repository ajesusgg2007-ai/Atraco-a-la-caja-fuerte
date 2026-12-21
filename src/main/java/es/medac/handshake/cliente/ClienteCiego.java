package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * CIEGO: el único que actúa, pero no ve nada. Pantalla en negro.
 * ←/→ = girar el dial / elegir cable o pestillo · ↑/↓ = mover pestillo (Bóveda) · ESPACIO = pulsar/cortar/abrir. Suena un pitido en cada acierto y dos en cada fallo.
 */
public class ClienteCiego extends ClienteBase {

    private static final String AYUDA_CAJA = "CIEGO · ←/→ girar el dial · ESPACIO pulsar";
    private static final String AYUDA_BOVEDA = "CIEGO · ←/→ elegir/girar · ↑/↓ pestillo · ESPACIO cortar/pulsar/abrir";

    private final JPanel negro = new JPanel(new BorderLayout());
    private final JLabel aviso = new JLabel(AYUDA_CAJA, SwingConstants.CENTER);
    /** Retrato en la sala de espera; durante la partida la pantalla queda en negro total. */
    private final JLabel retrato = new JLabel(Recursos.retrato(Rol.CIEGO, 300), SwingConstants.CENTER);
    private String ayuda = AYUDA_CAJA;

    public ClienteCiego(String[] args) {
        super(Rol.CIEGO, args);
        negro.setBackground(Color.BLACK);
        aviso.setForeground(new Color(0x333333));
        aviso.setFont(FUENTE_NORMAL);
        negro.add(retrato, BorderLayout.CENTER);
        negro.add(aviso, BorderLayout.SOUTH);
        add(negro, BorderLayout.CENTER);
        barraEstado().setForeground(new Color(0x555555));
        barraEstado().setBackground(Color.BLACK);
        barraEstado().setOpaque(true);

        negro.setFocusable(true);
        negro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                String orden = ordenDe(e.getKeyCode());
                if (orden != null) {
                    enviar(Protocolo.ACTION + " " + orden);
                }
            }
        });

        setSize(700, 500);
        setLocationRelativeTo(null);
        conectar();
        SwingUtilities.invokeLater(negro::requestFocusInWindow);
    }

    /** Teclas -> órdenes del dial: girar a izquierda/derecha y pulsar. */
    private static String ordenDe(int tecla) {
        switch (tecla) {
            case KeyEvent.VK_LEFT:
                return "LEFT";
            case KeyEvent.VK_RIGHT:
                return "RIGHT";
            case KeyEvent.VK_UP:
                return "UP";
            case KeyEvent.VK_DOWN:
                return "DOWN";
            case KeyEvent.VK_SPACE:
                return "PRESS";
            default:
                return null;
        }
    }

    @Override
    protected void recibir(String tipo, String datos) {
        if (Protocolo.FEEDBACK.equals(tipo)) {
            Toolkit.getDefaultToolkit().beep();
            if ("FAIL".equals(datos)) {
                Timer segundo = new Timer(250, e -> Toolkit.getDefaultToolkit().beep());
                segundo.setRepeats(false);
                segundo.start();
            }
        } else if (Protocolo.END.equals(tipo)) {
            aviso.setText(datos.startsWith("WIN") ? "¡Conseguido!" : "Se acabó el tiempo");
        } else if (Protocolo.STARTED.equals(tipo)) {
            aviso.setText(ayuda);
            retrato.setVisible(false);
        } else if (Protocolo.STATE.equals(tipo)) {
            retrato.setVisible(!"EN_JUEGO".equals(datos));
        } else if (Protocolo.THEME.equals(tipo)) {
            ayuda = Protocolo.TEMATICA_BOVEDA.equalsIgnoreCase(datos) ? AYUDA_BOVEDA : AYUDA_CAJA;
            aviso.setText(ayuda);
        }
        negro.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteCiego(args).setVisible(true));
    }
}
