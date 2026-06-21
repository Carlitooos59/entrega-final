package org.example.gui;

import org.example.service.Recepcionista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaPrincipal extends JFrame {

    private final Recepcionista recepcionista;
    private CardLayout cardLayout;
    private JPanel panelContenido;

    private PanelPacientes panelPacientes;
    private PanelOdontologos panelOdontologos;
    private PanelTurnos panelTurnos;
    private PanelBusquedas panelBusquedas;

    private static final Color COLOR_SIDEBAR    = new Color(44, 62, 80);
    private static final Color COLOR_BTN_NORMAL = new Color(52, 73, 94);
    private static final Color COLOR_BTN_HOVER  = new Color(52, 152, 219);

    public VentanaPrincipal(Recepcionista recepcionista) {
        this.recepcionista = recepcionista;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Clínica Dental - Sistema de Gestión");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 620));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSalida();
            }
        });
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(0, 0));

        add(crearSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);

        panelPacientes   = new PanelPacientes(recepcionista);
        panelOdontologos = new PanelOdontologos(recepcionista);
        panelTurnos      = new PanelTurnos(recepcionista);
        panelBusquedas   = new PanelBusquedas(recepcionista);

        panelContenido.add(panelPacientes,   "pacientes");
        panelContenido.add(panelOdontologos, "odontologos");
        panelContenido.add(panelTurnos,      "turnos");
        panelContenido.add(panelBusquedas,   "busquedas");

        add(panelContenido, BorderLayout.CENTER);

        JLabel statusBar = new JLabel("  Clínica Dental | Sistema de Gestión v1.0");
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.setForeground(new Color(100, 100, 100));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        add(statusBar, BorderLayout.SOUTH);

        cardLayout.show(panelContenido, "pacientes");
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 12, 25, 12));

        JLabel titulo = new JLabel("Clínica Dental");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(titulo);

        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel subtitulo = new JLabel("Sistema de Gestión");
        subtitulo.setForeground(new Color(149, 165, 166));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(subtitulo);

        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(52, 73, 94));
        sep.setMaximumSize(new Dimension(190, 2));
        sidebar.add(sep);

        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        String[][] secciones = {
            {"Pacientes",    "pacientes"},
            {"Odontólogos",  "odontologos"},
            {"Turnos",       "turnos"},
            {"Búsquedas",    "busquedas"}
        };

        for (String[] seccion : secciones) {
            JButton btn = crearBotonNavegacion(seccion[0]);
            String card = seccion[1];
            btn.addActionListener(e -> mostrarPanel(card));
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel version = new JLabel("v1.0 · POO-TPO");
        version.setForeground(new Color(100, 120, 130));
        version.setFont(new Font("SansSerif", Font.PLAIN, 10));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(version);

        return sidebar;
    }

    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menu: Gestión
        JMenu menuGestion = new JMenu("Gestión");
        menuGestion.setMnemonic('G');
        agregarMenuItem(menuGestion, "Pacientes",   'P', "pacientes");
        agregarMenuItem(menuGestion, "Odontólogos", 'O', "odontologos");
        agregarMenuItem(menuGestion, "Turnos",      'T', "turnos");
        menuGestion.addSeparator();
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.setMnemonic('S');
        itemSalir.setAccelerator(javax.swing.KeyStroke.getKeyStroke(
            java.awt.event.KeyEvent.VK_Q, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        itemSalir.addActionListener(e -> confirmarSalida());
        menuGestion.add(itemSalir);

        // Menu: Búsquedas
        JMenu menuBusqueda = new JMenu("Búsquedas");
        menuBusqueda.setMnemonic('B');
        agregarMenuItem(menuBusqueda, "Buscar...", 'B', "busquedas");

        // Menu: Ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        menuAyuda.setMnemonic('A');
        JMenuItem itemAcerca = new JMenuItem("Acerca de...");
        itemAcerca.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "Clínica Dental — Sistema de Gestión\n" +
            "Versión 1.0  |  POO-TPO\n\n" +
            "Módulos: Pacientes · Odontólogos · Turnos · Búsquedas\n" +
            "Persistencia automática en archivos .dat",
            "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(itemAcerca);

        menuBar.add(menuGestion);
        menuBar.add(menuBusqueda);
        menuBar.add(menuAyuda);
        return menuBar;
    }

    private void agregarMenuItem(JMenu menu, String texto, char mnemonic, String card) {
        JMenuItem item = new JMenuItem(texto);
        item.setMnemonic(mnemonic);
        item.addActionListener(e -> mostrarPanel(card));
        menu.add(item);
    }

    private void mostrarPanel(String card) {
        cardLayout.show(panelContenido, card);
        if ("turnos".equals(card))    panelTurnos.refrescarCombos();
        if ("busquedas".equals(card)) panelBusquedas.limpiar();
    }

    private JButton crearBotonNavegacion(String texto) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(186, 42));
        btn.setPreferredSize(new Dimension(186, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(COLOR_BTN_NORMAL);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(COLOR_BTN_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(COLOR_BTN_NORMAL); }
        });
        return btn;
    }

    private void confirmarSalida() {
        int opcion = JOptionPane.showConfirmDialog(
            this,
            "¿Desea cerrar la aplicación?\nLos datos fueron guardados automáticamente.",
            "Confirmar salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (opcion == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
