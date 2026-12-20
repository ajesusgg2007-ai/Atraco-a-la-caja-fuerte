package es.medac.handshake.cliente;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Lo que ve el MUDO: solo el código secreto en cifras grandes. Nunca el dial ni el progreso.
 * Datos: el código, p. ej. "4821".
 */
public class PanelCodigo extends PanelDatos {

    private static final Color FONDO = new Color(0x1C2026);
    private static final Color CASILLA = new Color(0x343A44);
    private static final Color CIFRA = new Color(0xF5C542);

    private String codigo = "";

    public PanelCodigo() {
        setPreferredSize(new Dimension(560, 400));
        setBackground(FONDO);
    }

    @Override
    public void setDatos(String datos) {
        codigo = datos.trim();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (codigo.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = codigo.length();
        int sep = 20;
        int lado = Math.min((getWidth() - (n + 1) * sep) / n, getHeight() - 120);
        int x0 = (getWidth() - (n * lado + (n - 1) * sep)) / 2;
        int y0 = (getHeight() - lado) / 2;

        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        g2.setColor(Color.LIGHT_GRAY);
        String titulo = "CÓDIGO DE LA CAJA (en orden)";
        g2.drawString(titulo, (getWidth() - g2.getFontMetrics().stringWidth(titulo)) / 2, y0 - 25);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) (lado * 0.7)));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < n; i++) {
            int x = x0 + i * (lado + sep);
            g2.setColor(CASILLA);
            g2.fillRoundRect(x, y0, lado, lado, 24, 24);
            String c = String.valueOf(codigo.charAt(i));
            g2.setColor(CIFRA);
            g2.drawString(c, x + (lado - fm.stringWidth(c)) / 2, y0 + (lado + fm.getAscent() - fm.getDescent()) / 2);
        }
    }
}
