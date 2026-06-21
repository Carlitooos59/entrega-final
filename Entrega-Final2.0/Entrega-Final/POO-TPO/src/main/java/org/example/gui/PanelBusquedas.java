package org.example.gui;

import org.example.exception.ClinicaException;
import org.example.model.Odontologo;
import org.example.model.Ortodoncista;
import org.example.model.Paciente;
import org.example.model.Turno;
import org.example.model.TurnoUrgente;
import org.example.service.Recepcionista;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PanelBusquedas extends JPanel {

    private final Recepcionista recepcionista;

    private JTabbedPane pestanias;
    private DefaultTableModel modeloResultados;
    private JTable tablaResultados;

    public PanelBusquedas(Recepcionista recepcionista) {
        this.recepcionista = recepcionista;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        setBackground(new Color(245, 246, 250));
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JLabel lblTitulo = new JLabel("Búsquedas");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(44, 62, 80));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Tabbed searches
        pestanias = new JTabbedPane();
        pestanias.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pestanias.addTab("Paciente por Apellido",   crearBusquedaPacienteApellido());
        pestanias.addTab("Paciente por ID",          crearBusquedaPorId("paciente"));
        pestanias.addTab("Odontólogo por ID",        crearBusquedaPorId("odontologo"));
        pestanias.addTab("Turnos por Rango de Fechas", crearBusquedaTurnosFechas());
        pestanias.addTab("Turnos por Odontólogo ID",   crearBusquedaTurnosPorEntidad("odontologo"));
        pestanias.addTab("Turnos por Paciente ID",     crearBusquedaTurnosPorEntidad("paciente"));

        add(pestanias, BorderLayout.NORTH);

        // Results table
        modeloResultados = new DefaultTableModel() {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaResultados = new JTable(modeloResultados);
        GUIUtils.configurarTabla(tablaResultados);

        JScrollPane scroll = new JScrollPane(tablaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            "Resultados",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 13),
            new Color(44, 62, 80)
        ));
        add(scroll, BorderLayout.CENTER);
    }

    // Tab: search patients by surname
    private JPanel crearBusquedaPacienteApellido() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);

        JTextField txtApellido = new JTextField(20);
        txtApellido.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JButton btnBuscar = GUIUtils.crearBoton("Buscar", new Color(52, 152, 219));
        JButton btnListarTodos = GUIUtils.crearBoton("Listar todos", new Color(39, 174, 96));
        btnListarTodos.setPreferredSize(new Dimension(130, 34));

        btnBuscar.addActionListener(e -> {
            String filtro = txtApellido.getText().trim().toLowerCase();
            List<Paciente> todos = recepcionista.listarPacientesOrdenadosPorApellido();
            List<Paciente> filtrados = todos.stream()
                .filter(p -> p.getApellido().toLowerCase().contains(filtro))
                .collect(java.util.stream.Collectors.toList());
            mostrarPacientes(filtrados);
        });

        btnListarTodos.addActionListener(e ->
            mostrarPacientes(recepcionista.listarPacientesOrdenadosPorApellido()));

        panel.add(new JLabel("Apellido contiene:"));
        panel.add(txtApellido);
        panel.add(btnBuscar);
        panel.add(btnListarTodos);
        return panel;
    }

    // Tab: generic search by ID
    private JPanel crearBusquedaPorId(String tipo) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);

        JTextField txtId = new JTextField(8);
        txtId.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JButton btnBuscar = GUIUtils.crearBoton("Buscar", new Color(52, 152, 219));

        btnBuscar.addActionListener(e -> {
            String texto = txtId.getText().trim();
            try {
                long id = Long.parseLong(texto);
                if ("paciente".equals(tipo)) {
                    Paciente p = recepcionista.buscarPaciente(id);
                    mostrarPacientes(List.of(p));
                } else {
                    Odontologo o = recepcionista.buscarOdontologo(id);
                    mostrarOdontologos(List.of(o));
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un ID numérico válido.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ClinicaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No encontrado", JOptionPane.INFORMATION_MESSAGE);
                modeloResultados.setRowCount(0);
            }
        });

        panel.add(new JLabel("ID:"));
        panel.add(txtId);
        panel.add(btnBuscar);
        return panel;
    }

    // Tab: search appointments by date range
    private JPanel crearBusquedaTurnosFechas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);

        JTextField txtDesde = new JTextField(10);
        JTextField txtHasta = new JTextField(10);
        txtDesde.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtHasta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDesde.setToolTipText("yyyy-MM-dd");
        txtHasta.setToolTipText("yyyy-MM-dd");

        JButton btnBuscar = GUIUtils.crearBoton("Buscar", new Color(52, 152, 219));

        btnBuscar.addActionListener(e -> {
            try {
                LocalDate desde = LocalDate.parse(txtDesde.getText().trim());
                LocalDate hasta = LocalDate.parse(txtHasta.getText().trim());
                if (desde.isAfter(hasta)) {
                    JOptionPane.showMessageDialog(this, "La fecha 'desde' debe ser anterior o igual a 'hasta'.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                List<Turno> turnos = recepcionista.buscarTurnosPorRangoFechas(desde, hasta);
                mostrarTurnos(turnos);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use yyyy-MM-dd.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ClinicaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel("Desde (yyyy-MM-dd):"));
        panel.add(txtDesde);
        panel.add(new JLabel("Hasta (yyyy-MM-dd):"));
        panel.add(txtHasta);
        panel.add(btnBuscar);
        return panel;
    }

    // Tab: search appointments by dentist or patient ID
    private JPanel crearBusquedaTurnosPorEntidad(String entidad) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);

        String etiqueta = "odontólogo".equals(entidad) ? "ID Odontólogo:" : "ID Paciente:";
        JTextField txtId = new JTextField(8);
        txtId.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JButton btnBuscar = GUIUtils.crearBoton("Buscar", new Color(52, 152, 219));

        btnBuscar.addActionListener(e -> {
            String texto = txtId.getText().trim();
            try {
                long id = Long.parseLong(texto);
                List<Turno> turnos;
                if ("odontologo".equals(entidad)) {
                    turnos = recepcionista.filtrarTurnosPorOdontologo(id);
                } else {
                    turnos = recepcionista.filtrarTurnosPorPaciente(id);
                }
                mostrarTurnos(turnos);
                if (turnos.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No se encontraron turnos para ese ID.", "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un ID numérico válido.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ClinicaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel(etiqueta));
        panel.add(txtId);
        panel.add(btnBuscar);
        return panel;
    }

    private void mostrarPacientes(List<Paciente> lista) {
        String[] cols = {"ID", "Nombre", "Apellido", "DNI", "Fecha Alta", "Domicilio"};
        modeloResultados.setColumnIdentifiers(cols);
        modeloResultados.setRowCount(0);
        for (Paciente p : lista) {
            modeloResultados.addRow(new Object[]{
                p.getId(), p.getNombre(), p.getApellido(),
                p.getDni(), p.getFechaAlta(), p.getDomicilio()
            });
        }
        ajustarColumnas(new int[]{45, 130, 130, 80, 100, 300});
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron pacientes.", "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void mostrarOdontologos(List<Odontologo> lista) {
        String[] cols = {"ID", "Especialidad", "Nombre", "Apellido", "Matrícula"};
        modeloResultados.setColumnIdentifiers(cols);
        modeloResultados.setRowCount(0);
        for (Odontologo o : lista) {
            String tipo = (o instanceof Ortodoncista) ? "Ortodoncista" : "Endodoncista";
            modeloResultados.addRow(new Object[]{o.getId(), tipo, o.getNombre(), o.getApellido(), o.getMatricula()});
        }
        ajustarColumnas(new int[]{45, 130, 150, 150, 130});
    }

    private void mostrarTurnos(List<Turno> lista) {
        String[] cols = {"ID", "Tipo", "Paciente", "Odontólogo", "Fecha", "Hora", "Prioridad", "Estado"};
        modeloResultados.setColumnIdentifiers(cols);
        modeloResultados.setRowCount(0);
        lista.sort((a, b) -> {
            int cmp = a.getFecha().compareTo(b.getFecha());
            return cmp != 0 ? cmp : a.getHora().compareTo(b.getHora());
        });
        for (Turno t : lista) {
            String tipo = (t instanceof TurnoUrgente) ? "Urgente" : "Control";
            String prio = (t instanceof TurnoUrgente) ? String.valueOf(((TurnoUrgente) t).getPrioridad()) : "-";
            modeloResultados.addRow(new Object[]{
                t.getId(), tipo,
                t.getPaciente().getApellido() + ", " + t.getPaciente().getNombre(),
                t.getOdontologo().getApellido() + ", " + t.getOdontologo().getNombre(),
                t.getFecha(), t.getHora(), prio,
                t.getEstado().toString()
            });
        }
        ajustarColumnas(new int[]{35, 65, 150, 150, 90, 55, 55, 85});
    }

    private void ajustarColumnas(int[] anchos) {
        for (int i = 0; i < anchos.length && i < tablaResultados.getColumnCount(); i++) {
            tablaResultados.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    void limpiar() {
        modeloResultados.setRowCount(0);
        modeloResultados.setColumnIdentifiers(new String[]{});
    }
}
