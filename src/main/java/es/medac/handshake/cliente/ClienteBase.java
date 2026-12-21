package es.medac.handshake.cliente;

import es.medac.handshake.comun.Conexion;
import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.IOException;

/**
 * Ventana común a todos los clientes: conecta con el servidor, se presenta
 * con su rol y reparte los mensajes recibidos al método recibir().
 *
 * Argumentos del main de cada cliente: [ipServidor] [puerto]  (por defecto localhost 5000)
 */
public abstract class ClienteBase extends JFrame {

    protected static final Font FUENTE_GRANDE = new Font(Font.SANS_SERIF, Font.BOLD, 36);
    protected static final Font FUENTE_NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 18);

    private final Rol rol;
    private final String host;
    private final int puerto;
    private final JLabel barraEstado = new JLabel(" ");
    private Conexion conexion;

    protected ClienteBase(Rol rol, String[] args) {
        super("HANDSHAKE · " + rol);
        this.rol = rol;
        this.host = args.length > 0 ? args[0] : "localhost";
        this.puerto = args.length > 1 ? Integer.parseInt(args[1]) : Protocolo.PUERTO_POR_DEFECTO;

        javax.swing.ImageIcon icono = Recursos.retrato(rol, 64);
        if (icono != null) {
            setIconImage(icono.getImage());
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        barraEstado.setFont(FUENTE_NORMAL);
        barraEstado.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(barraEstado, BorderLayout.SOUTH);
    }

    /** Llamar al final del constructor de cada cliente. */
    protected void conectar() {
        mostrarEstado("Conectando con " + host + ":" + puerto + "...");
        Thread t = new Thread(() -> {
            try {
                conexion = Conexion.conectar(host, puerto, 30);
                conexion.escuchar(
                        linea -> SwingUtilities.invokeLater(() -> despachar(linea)),
                        () -> SwingUtilities.invokeLater(() -> mostrarEstado("Desconectado del servidor")));
                conexion.enviar(Protocolo.HELLO + " " + rol);
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> mostrarEstado("No se pudo conectar: " + e.getMessage()));
            }
        }, "conexion");
        t.setDaemon(true);
        t.start();
    }

    private void despachar(String linea) {
        String[] partes = Protocolo.partir(linea);
        switch (partes[0]) {
            case Protocolo.WELCOME:
                mostrarEstado(rol + " conectado a " + host + ":" + puerto);
                break;
            case Protocolo.ERROR:
                JOptionPane.showMessageDialog(this, partes[1], "Error del servidor", JOptionPane.ERROR_MESSAGE);
                break;
            default:
                break;
        }
        recibir(partes[0], partes[1]);
    }

    /** Cada cliente decide qué hace con cada tipo de mensaje. */
    protected abstract void recibir(String tipo, String datos);

    protected void enviar(String mensaje) {
        if (conexion != null) {
            conexion.enviar(mensaje);
        }
    }

    protected Rol getRol() {
        return rol;
    }

    protected void mostrarEstado(String texto) {
        barraEstado.setText(texto);
    }

    protected JLabel barraEstado() {
        return barraEstado;
    }
}
