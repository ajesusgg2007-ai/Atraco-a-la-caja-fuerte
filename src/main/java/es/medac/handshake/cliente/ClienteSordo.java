package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.SwingUtilities;

/**
 * SORDO: ve el tablero y lo que hace el Ciego, pero NO sabe el objetivo.
 * Lleva cascos: entiende al Mudo por gestos y da instrucciones habladas al Ciego.
 */
public class ClienteSordo extends ClienteVisual {

    public ClienteSordo(String[] args) {
        super(Rol.SORDO, args, "SORDO · Mira el dial y guía al Ciego con la voz",
                "SORDO · Mira cables, dial y cerrojos y guía al Ciego con la voz", new PanelBoveda());
        conectar();
    }

    @Override
    protected void recibir(String tipo, String datos) {
        if (Protocolo.BOARD.equals(tipo)) {
            panel.setDatos(datos);
        } else {
            recibirComun(tipo, datos);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteSordo(args).setVisible(true));
    }
}
