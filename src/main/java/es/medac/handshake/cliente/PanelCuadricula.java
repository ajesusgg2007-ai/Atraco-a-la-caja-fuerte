package es.medac.handshake.cliente;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Dibuja una cuadrícula a partir de un texto "fila/fila/fila", un carácter por casilla.
 *   '.' vacía   'C' cursor   'X' activada   '@' cursor sobre activada   dígito: casilla numerada
 * Cualquier otro carácter se pinta tal cual: podéis reutilizarlo en vuestra temática
 * o sustituirlo por un panel con imágenes.
 */
public class PanelCuadricula extends JPanel {

    private static final Color VACIA = new Color(0xF2F4F7);
    private static final Color BORDE = new Color(0xB0B8C4);
    private static final Color CURSOR = new Color(0x1E5BB8);
    private static final Color ACTIVADA = new Color(0x2E9E5B);
    private static final Color NUMERO = new Color(0xF0A020);

    private String[] filas = new String[0];

    public PanelCuadricula() {
        setPreferredSize(new Dimension(520, 520));
        setBackground(Color.WHITE);
    }

    public void setDatos(String datos) {
        filas = datos == null || datos.isBlank() ? new String[0] : datos.split("/");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (filas.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int columnas = 0;
        for (String f : filas) {
            columnas = Math.max(columnas, f.length());
        }
        int lado = Math.min((getWidth() - 20) / columnas, (getHeight() - 20) / filas.length);
        int x0 = (getWidth() - lado * columnas) / 2;
        int y0 = (getHeight() - lado * filas.length) / 2;
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, lado / 2)));
        FontMetrics fm = g2.getFontMetrics();

        for (int f = 0; f < filas.length; f++) {
            for (int c = 0; c < filas[f].length(); c++) {
                char ch = filas[f].charAt(c);
                int x = x0 + c * lado;
                int y = y0 + f * lado;
                g2.setColor(colorDe(ch));
                g2.fillRoundRect(x + 3, y + 3, lado - 6, lado - 6, 12, 12);
                g2.setColor(BORDE);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(x + 3, y + 3, lado - 6, lado - 6, 12, 12);
                if (ch == '@') {
                    g2.setColor(CURSOR);
                    g2.setStroke(new BasicStroke(6));
                    g2.drawRoundRect(x + 6, y + 6, lado - 12, lado - 12, 10, 10);
                }
                String texto = textoDe(ch);
                if (!texto.isEmpty()) {
                    g2.setColor(Color.WHITE);
                    g2.drawString(texto, x + (lado - fm.stringWidth(texto)) / 2,
                            y + (lado + fm.getAscent() - fm.getDescent()) / 2);
                }
            }
        }
    }

    private static Color colorDe(char ch) {
        switch (ch) {
            case 'C':
                return CURSOR;
            case 'X':
            case '@':
                return ACTIVADA;
            case '.':
                return VACIA;
            default:
                return Character.isDigit(ch) ? NUMERO : Color.GRAY;
        }
    }

    private static String textoDe(char ch) {
        if (ch == '.' || ch == 'X' || ch == '@' || ch == 'C') {
            return "";
        }
        return String.valueOf(ch);
    }
}
