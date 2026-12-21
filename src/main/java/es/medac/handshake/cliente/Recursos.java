package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo.Rol;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Locale;

/**
 * Retratos de los personajes (src/main/resources/assets/ciego|sordo|mudo.png|jpg).
 * Van dentro del jar. Si falta alguno, se devuelve null y el cliente sigue funcionando sin él.
 */
final class Recursos {

    private static final String[] EXTENSIONES = {".png", ".jpg"};

    private Recursos() {
    }

    /** Retrato del rol escalado a 'alto' píxeles, o null si no hay imagen. */
    static ImageIcon retrato(Rol rol, int alto) {
        for (String ext : EXTENSIONES) {
            URL url = Recursos.class.getResource("/assets/" + rol.name().toLowerCase(Locale.ROOT) + ext);
            if (url == null) {
                continue;
            }
            try {
                BufferedImage img = ImageIO.read(url);
                if (img == null) {
                    return null;
                }
                int ancho = Math.max(1, img.getWidth() * alto / img.getHeight());
                return new ImageIcon(img.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }

    /** "Ficha policial": retrato con marco y el nombre del rol debajo. Sin imagen, solo el nombre. */
    static JLabel ficha(Rol rol, int alto) {
        JLabel ficha = new JLabel("EL " + rol, retrato(rol, alto), SwingConstants.CENTER);
        ficha.setHorizontalTextPosition(SwingConstants.CENTER);
        ficha.setVerticalTextPosition(SwingConstants.BOTTOM);
        ficha.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        ficha.setForeground(Color.WHITE);
        ficha.setBackground(new Color(0x1C2026));
        ficha.setOpaque(true);
        ficha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xF5C542), 3),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        return ficha;
    }
}
