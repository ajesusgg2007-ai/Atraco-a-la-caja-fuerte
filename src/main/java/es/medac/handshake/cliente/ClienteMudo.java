package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.SwingUtilities;

/**
 * MUDO: conoce el objetivo, pero NO ve el tablero. No puede hablar: solo gestos.
 */
public class ClienteMudo extends ClienteVisual {

    public ClienteMudo(String[] args) {
        super(Rol.MUDO, args, "MUDO · Explica el código al Sordo con gestos",
                "MUDO · Explica al Sordo con gestos cada fase del atraco", new PanelManual());
        conectar();
    }

    @Override
    protected void recibir(String tipo, String datos) {
        if (Protocolo.GOAL.equals(tipo)) {
            panel.setDatos(datos);
        } else {
            recibirComun(tipo, datos);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteMudo(args).setVisible(true));
    }
}
