package es.medac.handshake.cliente;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Lo que ve el SORDO. Entiende los dos formatos de tablero:
 *   - caja fuerte simple: "dial;hechos;total;ultima"           -> se lo pasa al PanelDial
 *   - bóveda:             "CABLES|...", "DIAL|...", "CERROJOS|...", "ABIERTA"  (ver JuegoBoveda)
 */
public class PanelBoveda extends PanelDatos {

    private static final String DIAL = "DIAL";
    private static final String FASE = "FASE";

    private static final Color FONDO = new Color(0x2B2F36);
    private static final Color METAL = new Color(0x9AA3AE);
    private static final Color METAL_OSCURO = new Color(0x5C636D);
    private static final Color CURSOR = new Color(0xF5C542);
    private static final Color OK = new Color(0x2ECC71);
    private static final Color FALLO = new Color(0xE74C3C);

    private final CardLayout cartas = new CardLayout();
    private final PanelDial dial = new PanelDial();
    private final Lienzo lienzo = new Lienzo();

    private String fase = "";
    private int cursor;
    private String[] elementos = new String[0];
    private String ultima = "-";

    public PanelBoveda() {
        setLayout(cartas);
        add(dial, DIAL);
        add(lienzo, FASE);
    }

    @Override
    public void setDatos(String datos) {
        String[] p = datos.split("\\|");
        switch (p[0]) {
            case "CABLES":
            case "CERROJOS":
                if (p.length == 4) {
                    try {
                        fase = p[0];
                        cursor = Integer.parseInt(p[1]);
                        elementos = "CABLES".equals(fase) ? p[2].split(",") : p[2].split("");
                        ultima = p[3];
                        mostrar(FASE);
                        return;
                    } catch (NumberFormatException e) {
                        break;
                    }
                }
                break;
            case "ABIERTA":
                fase = "ABIERTA";
                mostrar(FASE);
                return;
            case "DIAL":
                dial.setDatos(p.length > 1 ? p[1] : "");
                mostrar(DIAL);
                return;
            default:
                dial.setDatos(datos); // caja fuerte simple (o "" para limpiar)
                mostrar(DIAL);
                return;
        }
        dial.setDatos("");
        mostrar(DIAL);
    }

    private void mostrar(String carta) {
        cartas.show(this, carta);
        lienzo.repaint();
    }

    /** Colores de los cables; los comparte el panel del Mudo. */
    static Color colorCable(String nombre) {
        switch (nombre) {
            case "ROJO":
                return new Color(0xE0442E);
            case "AZUL":
                return new Color(0x2F80ED);
            case "VERDE":
                return new Color(0x27AE60);
            case "AMARILLO":
                return new Color(0xF2C94C);
            case "BLANCO":
                return new Color(0xF2F2F2);
            case "NEGRO":
                return new Color(0x111111);
            default:
                return Color.GRAY;
        }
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
                    titulo(g2, "FASE 1/3 · ALARMA");
                    pintarCables(g2);
                    break;
                case "CERROJOS":
                    titulo(g2, "FASE 3/3 · CERROJOS");
                    pintarCerrojos(g2);
                    break;
                case "ABIERTA":
                    g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
                    centrado(g2, "¡BÓVEDA ABIERTA!", OK, getHeight() / 2);
                    return;
                default:
                    return;
            }
            pintarManos(g2);
        }

        private void titulo(Graphics2D g2, String texto) {
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            centrado(g2, texto, Color.LIGHT_GRAY, 40);
        }

        private void pintarCables(Graphics2D g2) {
            int n = elementos.length;
            int arriba = 80;
            int abajo = getHeight() - 140;
            int paso = getWidth() / (n + 1);
            // regletas de conexión
            g2.setColor(METAL_OSCURO);
            g2.fillRoundRect(paso / 2, arriba - 16, getWidth() - paso, 16, 8, 8);
            g2.fillRoundRect(paso / 2, abajo, getWidth() - paso, 16, 8, 8);
            for (int i = 0; i < n; i++) {
                boolean cortado = elementos[i].endsWith("*");
                String nombre = cortado ? elementos[i].substring(0, elementos[i].length() - 1) : elementos[i];
                int x = paso * (i + 1);
                int medio = (arriba + abajo) / 2;
                Color c = colorCable(nombre);
                g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.DARK_GRAY);
                if (cortado) {
                    g2.drawLine(x, arriba, x - 8, medio - 25);
                    g2.drawLine(x, abajo, x + 8, medio + 25);
                } else {
                    g2.drawLine(x, arriba, x, abajo);
                }
                g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(c);
                if (cortado) {
                    g2.drawLine(x, arriba, x - 8, medio - 25);
                    g2.drawLine(x, abajo, x + 8, medio + 25);
                } else {
                    g2.drawLine(x, arriba, x, abajo);
                }
                // nombre bajo la regleta
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(cortado ? Color.GRAY : Color.WHITE);
                g2.drawString(nombre, x - fm.stringWidth(nombre) / 2, abajo + 36);
                if (i == cursor) {
                    pintarCursor(g2, x, abajo + 46);
                }
            }
        }

        private void pintarCerrojos(Graphics2D g2) {
            int n = elementos.length;
            int paso = getWidth() / (n + 1);
            int alto = Math.min(260, getHeight() - 260);
            int y0 = 90;
            for (int i = 0; i < n; i++) {
                int x = paso * (i + 1);
                boolean sube = "U".equals(elementos[i]);
                // guía
                g2.setColor(METAL_OSCURO);
                g2.fillRoundRect(x - 22, y0, 44, alto, 22, 22);
                // pestillo
                int yPestillo = sube ? y0 + 6 : y0 + alto - 76;
                g2.setColor(METAL);
                g2.fillRoundRect(x - 34, yPestillo, 68, 70, 14, 14);
                g2.setColor(Color.BLACK);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
                FontMetrics fm = g2.getFontMetrics();
                String flecha = sube ? "▲" : "▼";
                g2.drawString(flecha, x - fm.stringWidth(flecha) / 2, yPestillo + 48);
                if (i == cursor) {
                    pintarCursor(g2, x, y0 + alto + 14);
                }
            }
        }

        private void pintarCursor(Graphics2D g2, int x, int y) {
            int[] xs = {x, x - 14, x + 14};
            int[] ys = {y, y + 20, y + 20};
            g2.setColor(CURSOR);
            g2.fillPolygon(xs, ys, 3);
        }

        private void pintarManos(Graphics2D g2) {
            String texto;
            Color color = Color.WHITE;
            switch (ultima) {
                case "IZQ":
                    texto = "Manos: ← se mueve a la izquierda";
                    break;
                case "DER":
                    texto = "Manos: → se mueve a la derecha";
                    break;
                case "SUBE":
                    texto = "Manos: ▲ sube el pestillo";
                    break;
                case "BAJA":
                    texto = "Manos: ▼ baja el pestillo";
                    break;
                case "OK":
                    texto = "Manos: ✂ corta ✓ ¡bien!";
                    color = OK;
                    break;
                case "FALLO":
                    texto = "CABLES".equals(fase) ? "Manos: ✂ cable equivocado ✗" : "Manos: gira el volante ✗ no abre";
                    color = FALLO;
                    break;
                default:
                    texto = "Manos: quietas";
                    break;
            }
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
            centrado(g2, texto, color, getHeight() - 30);
        }

        private void centrado(Graphics2D g2, String texto, Color color, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(color);
            g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, y);
        }
    }
}
