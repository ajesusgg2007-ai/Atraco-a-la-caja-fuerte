package es.medac.handshake.cliente;

import javax.swing.JPanel;

/** Panel central del SORDO o del MUDO: se repinta con cada línea BOARD o GOAL que llega. */
public abstract class PanelDatos extends JPanel {

    /** Datos tal cual llegan del servidor; "" para limpiar el panel. */
    public abstract void setDatos(String datos);
}
