package es.medac.handshake.cliente;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Lo que ve el SORDO: el dial de la caja fuerte, las luces de cifras ya metidas
 * y lo último que han hecho las manos del Ciego.
 * Datos: "dial;hechos;total;ultima"  (ver JuegoCajaFuerte).
 */
public class PanelDial extends PanelDatos {

    private static final Color FONDO = new Color(0x2B2F36);
    private static final Color METAL = new Color(0x9AA3AE);
    private static final Color METAL_OSCURO = new Color(0x5C636D);
    private static final Color AGUJA = new Color(0xE0442E);
    private static final Color LED_ON = new Color(0x2ECC71);
    private static final Color LED_OFF = new Color(0x40464F);
    private static final Color FALLO = new Color(0xE74C3C);

    private int dial = -1;
    private int hechos;
    private int total;
    private String ultima = "-";

    public PanelDial() {
        setPreferredSize(new Dimension(560, 560));
        setBackground(FONDO);
    }

    @Override
    public void setDatos(String datos) {
        String[] p = datos.split(";");
        if (p.length == 4) {
            try {
                dial = Integer.parseInt(p[0]);
                hechos = Integer.parseInt(p[1]);
                total = Integer.parseInt(p[2]);
                ultima = p[3];
            } catch (NumberFormatException e) {
                dial = -1;
            }
        } else {
            dial = -1;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (dial < 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int zonaLeds = 60;
        int zonaManos = 70;
        int radio = Math.max(40, Math.min(w, h - zonaLeds - zonaManos) / 2 - 20);
        int cx = w / 2;
        int cy = zonaLeds + 10 + radio;

        pintarLeds(g2, cx, 15);
        pintarDial(g2, cx, cy, radio);
        pintarManos(g2, cx, cy + radio + 50);
    }

    private void pintarLeds(Graphics2D g2, int cx, int y) {
        int d = 30;
        int sep = 18;
        int ancho = total * d + (total - 1) * sep;
        int x = cx - ancho / 2;
        for (int i = 0; i < total; i++) {
            g2.setColor(i < hechos ? LED_ON : LED_OFF);
            g2.fillOval(x + i * (d + sep), y, d, d);
        }
    }

    private void pintarDial(Graphics2D g2, int cx, int cy, int r) {
        g2.setColor(METAL_OSCURO);
        g2.fillOval(cx - r - 8, cy - r - 8, 2 * (r + 8), 2 * (r + 8));
        g2.setColor(METAL);
        g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);

        // Números alrededor: el que marca la aguja queda arriba (el dial gira, la aguja no).
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(14, r / 5)));
        FontMetrics fm = g2.getFontMetrics();
        for (int n = 0; n < 10; n++) {
            double ang = Math.toRadians(-90 + (n - dial) * 36);
            int tx = cx + (int) (Math.cos(ang) * r * 0.75);
            int ty = cy + (int) (Math.sin(ang) * r * 0.75);
            String s = String.valueOf(n);
            g2.setColor(n == dial ? AGUJA : Color.BLACK);
            g2.drawString(s, tx - fm.stringWidth(s) / 2, ty + fm.getAscent() / 2 - 2);
        }

        // Aguja fija arriba.
        g2.setColor(AGUJA);
        g2.setStroke(new BasicStroke(5));
        g2.drawLine(cx, cy - r - 14, cx, cy - r + 14);

        // Número actual grande en el centro.
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(20, r / 3)));
        FontMetrics grande = g2.getFontMetrics();
        String actual = String.valueOf(dial);
        g2.setColor(Color.WHITE);
        g2.drawString(actual, cx - grande.stringWidth(actual) / 2, cy + (grande.getAscent() - grande.getDescent()) / 2);
    }

    private void pintarManos(Graphics2D g2, int cx, int y) {
        String texto;
        Color color = Color.WHITE;
        switch (ultima) {
            case "IZQ":
                texto = "Manos: ↺ gira a la izquierda";
                break;
            case "DER":
                texto = "Manos: ↻ gira a la derecha";
                break;
            case "OK":
                texto = "Manos: pulsa ✓ ¡clic!";
                color = LED_ON;
                break;
            case "FALLO":
                texto = "Manos: pulsa ✗ número equivocado";
                color = FALLO;
                break;
            default:
                texto = "Manos: quietas";
                break;
        }
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, y);
    }
}
