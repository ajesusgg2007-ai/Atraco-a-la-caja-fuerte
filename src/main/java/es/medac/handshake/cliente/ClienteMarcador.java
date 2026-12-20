package es.medac.handshake.cliente;

import es.medac.handshake.comun.Protocolo;
import es.medac.handshake.comun.Protocolo.Rol;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * MARCADOR: lo maneja un miembro del grupo en la mesa (o se proyecta para el público).
 * Registra el equipo visitante, empieza y reinicia partidas y muestra el podio de la temática.
 */
public class ClienteMarcador extends ClienteBase {

    private static final String[] CICLOS = {"DAM", "DAW", "ASIR", "SMR", "Otro"};
    private static final String[] COLUMNAS = {"Puesto", "Equipo", "Ciclo", "Tiempo", "Errores"};

    private final JTextField equipo = new JTextField(14);
    private final JComboBox<String> ciclo = new JComboBox<>(CICLOS);
    private final JButton empezar = new JButton("Empezar partida");
    private final JButton nueva = new JButton("Nueva partida");
    private final JButton exportar = new JButton("Exportar podio (CSV)");
    private final JLabel titulo = new JLabel("HANDSHAKE", SwingConstants.CENTER);
    private final JLabel estado = new JLabel("Estado: -", SwingConstants.CENTER);
    private final JLabel reloj = new JLabel("--:--", SwingConstants.CENTER);
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private String tematica = "CajaFuerte";

    public ClienteMarcador(String[] args) {
        super(Rol.MARCADOR, args);
        ciclo.setEditable(true);

        titulo.setFont(FUENTE_GRANDE);
        reloj.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 64));
        estado.setFont(FUENTE_NORMAL);

        JPanel formulario = new JPanel(new FlowLayout());
        JLabel etiquetaEquipo = new JLabel("Equipo:");
        JLabel etiquetaCiclo = new JLabel("Ciclo:");
        for (java.awt.Component c : new java.awt.Component[]{etiquetaEquipo, equipo, etiquetaCiclo, ciclo,
                empezar, nueva, exportar}) {
            c.setFont(FUENTE_NORMAL);
        }
        formulario.add(etiquetaEquipo);
        formulario.add(equipo);
        formulario.add(etiquetaCiclo);
        formulario.add(ciclo);
        formulario.add(empezar);
        formulario.add(nueva);

        JPanel textos = new JPanel(new GridLayout(3, 1));
        textos.add(titulo);
        textos.add(reloj);
        textos.add(estado);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(textos, BorderLayout.CENTER);
        cabecera.add(formulario, BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
        tabla.setRowHeight(40);
        tabla.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        JPanel podio = new JPanel(new BorderLayout());
        podio.setBorder(BorderFactory.createTitledBorder("Podio · 5 mejores tiempos"));
        podio.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(exportar);
        podio.add(pie, BorderLayout.SOUTH);
        add(podio, BorderLayout.CENTER);

        empezar.addActionListener(e -> empezar());
        nueva.addActionListener(e -> {
            enviar(Protocolo.RESTART);
            equipo.setText("");
        });
        exportar.addActionListener(e -> exportarCsv());

        setSize(1100, 750);
        setLocationRelativeTo(null);
        conectar();
    }

    private void empezar() {
        String nombre = Protocolo.limpiar(equipo.getText());
        String c = Protocolo.limpiar(String.valueOf(ciclo.getSelectedItem()));
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre del equipo");
            return;
        }
        enviar(Protocolo.START + " " + nombre + ";" + c);
    }

    @Override
    protected void recibir(String tipo, String datos) {
        switch (tipo) {
            case Protocolo.THEME:
                tematica = datos;
                titulo.setText("HANDSHAKE · " + datos);
                break;
            case Protocolo.STATE:
                estado.setText("Estado: " + datos);
                empezar.setEnabled("LISTOS".equals(datos));
                break;
            case Protocolo.WAIT:
                mostrarEstado("Jugadores conectados: " + datos);
                break;
            case Protocolo.STARTED:
            case Protocolo.TIME:
                int s = Integer.parseInt(datos);
                reloj.setText(Protocolo.formatoTiempo(s));
                reloj.setForeground(s <= 30 ? Color.RED : Color.BLACK);
                break;
            case Protocolo.END:
                String[] p = datos.split(" ");
                reloj.setForeground("WIN".equals(p[0]) ? new Color(0x2E9E5B) : Color.RED);
                reloj.setText(("WIN".equals(p[0]) ? "¡VICTORIA! " : "DERROTA ")
                        + Protocolo.formatoTiempo(Integer.parseInt(p[1])));
                break;
            case Protocolo.PODIUM:
                pintarPodio(datos);
                break;
            default:
                break;
        }
    }

    private void pintarPodio(String datos) {
        modelo.setRowCount(0);
        if (datos.isBlank()) {
            return;
        }
        for (String fila : datos.split("\\|")) {
            String[] c = fila.split(";", -1);
            modelo.addRow(new Object[]{c[0] + "º", c[1], c[2],
                    Protocolo.formatoTiempo(Integer.parseInt(c[3])), c[4]});
        }
    }

    private void exportarCsv() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("podio_" + tematica.replaceAll("\\W+", "_") + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try (PrintWriter pw = new PrintWriter(selector.getSelectedFile(), StandardCharsets.UTF_8)) {
            pw.println("tematica;puesto;equipo;ciclo;tiempo;errores");
            for (int i = 0; i < modelo.getRowCount(); i++) {
                pw.println(tematica + ";" + modelo.getValueAt(i, 0) + ";" + modelo.getValueAt(i, 1) + ";"
                        + modelo.getValueAt(i, 2) + ";" + modelo.getValueAt(i, 3) + ";" + modelo.getValueAt(i, 4));
            }
            JOptionPane.showMessageDialog(this, "Podio guardado en " + selector.getSelectedFile());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteMarcador(args).setVisible(true));
    }
}
