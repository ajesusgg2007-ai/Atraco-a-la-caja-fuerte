package es.medac.handshake.cliente;

import es.medac.handshake.comun.Ajustes;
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
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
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
    private final JButton botonAjustes = new JButton("Ajustes…");
    private final JButton vaciar = new JButton("Vaciar podio");
    private final JLabel resumenAjustes = new JLabel("", SwingConstants.CENTER);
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
    private Ajustes ajustes = Ajustes.POR_DEFECTO;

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
                empezar, nueva, exportar, botonAjustes, vaciar, resumenAjustes}) {
            c.setFont(FUENTE_NORMAL);
        }
        formulario.add(etiquetaEquipo);
        formulario.add(equipo);
        formulario.add(etiquetaCiclo);
        formulario.add(ciclo);
        formulario.add(empezar);
        formulario.add(nueva);
        formulario.add(botonAjustes);

        JPanel textos = new JPanel(new GridLayout(4, 1));
        textos.add(titulo);
        textos.add(reloj);
        textos.add(estado);
        textos.add(resumenAjustes);
        pintarAjustes();
        JPanel banda = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 6));
        banda.setBackground(new Color(0x2B2F36));
        for (Rol r : new Rol[]{Rol.CIEGO, Rol.SORDO, Rol.MUDO}) {
            banda.add(Recursos.ficha(r, 120));
        }
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(banda, BorderLayout.NORTH);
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
        pie.add(vaciar);
        pie.add(exportar);
        podio.add(pie, BorderLayout.SOUTH);
        add(podio, BorderLayout.CENTER);

        empezar.addActionListener(e -> empezar());
        nueva.addActionListener(e -> {
            enviar(Protocolo.RESTART);
            equipo.setText("");
        });
        exportar.addActionListener(e -> exportarCsv());
        botonAjustes.addActionListener(e -> pedirAjustes());
        vaciar.addActionListener(e -> confirmarVaciado());

        setSize(1100, 900);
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

    /** Diálogo con los tres ajustes; el servidor los valida y responde con CONFIG o ERROR. */
    private void pedirAjustes() {
        JSpinner segundos = new JSpinner(new SpinnerNumberModel(ajustes.segundos(),
                Ajustes.MIN_SEGUNDOS, Ajustes.MAX_SEGUNDOS, 10));
        JSpinner cifras = new JSpinner(new SpinnerNumberModel(ajustes.cifras(),
                Ajustes.MIN_CIFRAS, Ajustes.MAX_CIFRAS, 1));
        JSpinner penalizacion = new JSpinner(new SpinnerNumberModel(ajustes.penalizacion(),
                Ajustes.MIN_PENALIZACION, Ajustes.MAX_PENALIZACION, 5));
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Duración (segundos):"));
        panel.add(segundos);
        panel.add(new JLabel("Cifras del código:"));
        panel.add(cifras);
        panel.add(new JLabel("Penalización por error (s):"));
        panel.add(penalizacion);
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Ajustes de partida",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion == JOptionPane.OK_OPTION) {
            enviar(Protocolo.CONFIG + " " + segundos.getValue() + ";" + cifras.getValue() + ";"
                    + penalizacion.getValue());
        }
    }

    private void confirmarVaciado() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "Se borrarán TODOS los resultados de la temática " + tematica + ".\nNo se puede deshacer. ¿Continuar?",
                "Vaciar podio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion == JOptionPane.YES_OPTION) {
            enviar(Protocolo.CLEAR);
        }
    }

    private void pintarAjustes() {
        resumenAjustes.setText("Partida: " + Protocolo.formatoTiempo(ajustes.segundos()) + " · "
                + ajustes.cifras() + " cifras · −" + ajustes.penalizacion() + " s por error");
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
                boolean enCurso = "EN_JUEGO".equals(datos) || "PAUSA".equals(datos);
                botonAjustes.setEnabled(!enCurso);
                vaciar.setEnabled(!enCurso);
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
            case Protocolo.CONFIG:
                try {
                    ajustes = Ajustes.desde(datos);
                    pintarAjustes();
                } catch (IllegalArgumentException ignorado) {
                    // el servidor siempre envía ajustes válidos
                }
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
