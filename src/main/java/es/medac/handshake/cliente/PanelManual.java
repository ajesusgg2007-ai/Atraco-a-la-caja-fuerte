package es.medac.handshake.cliente;

import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Lo que ve el MUDO: el "manual del atraco" de la fase actual. Nunca el tablero.
 * Entiende los dos formatos de objetivo:
 *   - caja fuerte simple: "4821"                                  -> se lo pasa al PanelCodigo
 *   - bóveda: "CABLES|AZUL,ROJO,VERDE", "DIAL|4821", "CERROJOS|UDDU", "ABIERTA"  (ver JuegoBoveda)
 */
public class PanelManual extends PanelDatos {

    private static final String CODIGO = "CODIGO";
    private static final String FASE = "FASE";

    private static final Color FONDO = new Color(0x1C2026);
    private static final Color CASILLA = new Color(0x343A44);
    private static final Color TINTA = new Color(0xF5C542);

    private final CardLayout cartas = new CardLayout();
    private final PanelCodigo codigo = new PanelCodigo();
    private final Lienzo lienzo = new Lienzo();

    private String fase = "";
    private String[] elementos = new String[0];

    public PanelManual() {
        setLayout(cartas);
        add(codigo, CODIGO);
        add(lienzo, FASE);
    }

    @Override
    public void setDatos(String datos) {
        String[] p = datos.split("\\|");
        switch (p[0]) {
            case "CABLES":
            case "CERROJOS":
                fase = p[0];
                String lista = p.length > 1 ? p[1] : "";
                elementos = "CABLES".equals(fase) ? lista.split(",") : lista.split("");
                cartas.show(this, FASE);
                break;
            case "ABIERTA":
                fase = "ABIERTA";
                cartas.show(this, FASE);
                break;
            case "DIAL":
                codigo.setDatos(p.length > 1 ? p[1] : "");
                cartas.show(this, CODIGO);
                break;
            default:
                codigo.setDatos(datos); // caja fuerte simple (o "" para limpiar)
                cartas.show(this, CODIGO);
                break;
        }
        lienzo.repaint();
    }

    private class Lienzo extends JPanel {

        Lienzo() {
            setBackground(FONDO);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch (fase) {
                case "CABLES":
                    titulo(g2, "FASE 1/3 · CORTA ESTOS CABLES (en orden)");
                    pintarCables(g2);
                    break;
                case "CERROJOS":
                    titulo(g2, "FASE 3/3 · DEJA LOS PESTILLOS ASÍ");
                    pintarCerrojos(g2);
                    break;
                case "ABIERTA":
                    g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
                    centrado(g2, "¡BÓVEDA ABIERTA!", new Color(0x2ECC71), getHeight() / 2);
                    break;
                default:
                    break;
            }
        }

        private void titulo(Graphics2D g2, String texto) {
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
            centrado(g2, texto, Color.LIGHT_GRAY, 50);
        }

        /** Una fila por cable: nº de orden, muestra del color y su nombre. */
        private void pintarCables(Graphics2D g2) {
            int n = elementos.length;
            int alto = Math.min(110, (getHeight() - 120) / Math.max(1, n));
            int ancho = Math.min(460, getWidth() - 60);
            int x = (getWidth() - ancho) / 2;
            int y = 80;
            for (int i = 0; i < n; i++) {
                int fy = y + i * alto;
                g2.setColor(CASILLA);
                g2.fillRoundRect(x, fy, ancho, alto - 14, 20, 20);
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, (alto - 14) / 2));
                FontMetrics fm = g2.getFontMetrics();
                int base = fy + (alto - 14 + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(TINTA);
                g2.drawString((i + 1) + "º", x + 20, base);
                g2.setColor(PanelBoveda.colorCable(elementos[i]));
                g2.fillRoundRect(x + 110, fy + (alto - 14) / 2 - 9, 120, 18, 18, 18);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(x + 110, fy + (alto - 14) / 2 - 9, 120, 18, 18, 18);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
                g2.setColor(Color.WHITE);
                g2.drawString(elementos[i], x + 250, fy + (alto - 14) / 2 + 9);
            }
        }

        /** Una casilla por pestillo con ▲ o ▼. */
        private void pintarCerrojos(Graphics2D g2) {
            int n = elementos.length;
            int sep = 20;
            int lado = Math.min((getWidth() - (n + 1) * sep) / Math.max(1, n), getHeight() - 160);
            int x0 = (getWidth() - (n * lado + (n - 1) * sep)) / 2;
            int y0 = (getHeight() - lado) / 2;
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) (lado * 0.6)));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                int x = x0 + i * (lado + sep);
                g2.setColor(CASILLA);
                g2.fillRoundRect(x, y0, lado, lado, 24, 24);
                String flecha = "U".equals(elementos[i]) ? "▲" : "▼";
                g2.setColor(TINTA);
                g2.drawString(flecha, x + (lado - fm.stringWidth(flecha)) / 2,
                        y0 + (lado + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        private void centrado(Graphics2D g2, String texto, Color color, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(color);
            g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, y);
        }
    }
}
