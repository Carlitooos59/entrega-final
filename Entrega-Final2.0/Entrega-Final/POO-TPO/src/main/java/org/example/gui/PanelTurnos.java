package org.example.gui;

import org.example.exception.ClinicaException;
import org.example.model.EstadoTurno;
import org.example.model.Odontologo;
import org.example.model.Ortodoncista;
import org.example.model.Paciente;
import org.example.model.Turno;
import org.example.model.TurnoControl;
import org.example.model.TurnoUrgente;
import org.example.service.Recepcionista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PanelTurnos extends JPanel {

    private final Recepcionista recepcionista;

    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JComboBox<String>                    cmbTipo;
    private JComboBox<ItemCombo<Paciente>>       cmbPaciente;
    private JComboBox<ItemCombo<Odontologo>>     cmbOdontologo;
    private JComboBox<EstadoTurno>               cmbEstado;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JSpinner   spnPrioridad;
    private JLabel     lblPrioridad;
    private JLabel     lblCargando;

    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnCancelar;

    private Border borderNormal;
    private Long idSeleccionado = null;

    public PanelTurnos(Recepcionista recepcionista) {
        this.recepcionista = recepcionista;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        setBackground(new Color(245, 246, 250));
        inicializarComponentes();
        refrescarCombos();
        cargarTabla();
    }

    private void inicializarComponentes() {
        JLabel lblTitulo = new JLabel("Gestión de Turnos");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(44, 62, 80));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(lblTitulo, BorderLayout.NORTH);

        String[] columnas = {"ID", "Tipo", "Paciente", "Odontólogo", "Fecha", "Hora", "Prioridad", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        GUIUtils.configurarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(90);

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0) cargarEnFormulario(fila);
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        scroll.setPreferredSize(new Dimension(0, 220));

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(245, 246, 250));

        JPanel barraInfo = new JPanel(new BorderLayout());
        barraInfo.setBackground(new Color(245, 246, 250));
        JLabel lblTabla = new JLabel("Listado de turnos registrados (ordenados por fecha y hora)");
        lblTabla.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblTabla.setForeground(new Color(120, 120, 120));
        lblCargando = new JLabel("  Cargando...");
        lblCargando.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblCargando.setForeground(new Color(52, 152, 219));
        lblCargando.setVisible(false);
        barraInfo.add(lblTabla, BorderLayout.WEST);
        barraInfo.add(lblCargando, BorderLayout.EAST);
        barraInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        panelTabla.add(barraInfo, BorderLayout.NORTH);
        panelTabla.add(scroll, BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        add(crearPanelFormulario(), BorderLayout.SOUTH);
    }

    @SuppressWarnings("unchecked")
    private JPanel crearPanelFormulario() {
        JPanel panelSur = new JPanel(new BorderLayout(8, 8));
        panelSur.setBackground(new Color(245, 246, 250));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            "Datos del Turno",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 13),
            new Color(44, 62, 80)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 10, 7, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipo       = new JComboBox<>(new String[]{"Control", "Urgente"});
        cmbPaciente   = new JComboBox<>();
        cmbOdontologo = new JComboBox<>();
        cmbEstado     = new JComboBox<>(EstadoTurno.values());
        txtFecha      = new JTextField(10);
        txtHora       = new JTextField(8);
        spnPrioridad  = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));

        cmbTipo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbPaciente.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbOdontologo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbEstado.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtFecha.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtHora.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtFecha.setToolTipText("Formato: yyyy-MM-dd  (ej: 2024-06-20)");
        txtHora.setToolTipText("Formato: HH:mm  (ej: 09:30)");

        borderNormal = txtFecha.getBorder();

        cmbTipo.addActionListener(e -> actualizarVisibilidadPrioridad());

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Tipo: *"), gbc);
        gbc.gridx = 1; form.add(cmbTipo, gbc);
        lblPrioridad = new JLabel("Prioridad (1-5): *");
        gbc.gridx = 2; form.add(lblPrioridad, gbc);
        gbc.gridx = 3; form.add(spnPrioridad, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Paciente: *"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; form.add(cmbPaciente, gbc);
        gbc.gridwidth = 1;

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Odontólogo: *"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; form.add(cmbOdontologo, gbc);
        gbc.gridwidth = 1;

        // Row 3
        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Fecha: *"), gbc);
        gbc.gridx = 1; form.add(txtFecha, gbc);
        gbc.gridx = 2; form.add(new JLabel("Hora: *"), gbc);
        gbc.gridx = 3; form.add(txtHora, gbc);
        gbc.gridx = 4;
        JLabel hint = new JLabel("(HH:mm)");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(130, 130, 130));
        form.add(hint, gbc);

        // Row 4
        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1; form.add(cmbEstado, gbc);

        actualizarVisibilidadPrioridad();

        panelSur.add(form, BorderLayout.CENTER);
        panelSur.add(crearPanelBotones(), BorderLayout.SOUTH);
        return panelSur;
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panel.setBackground(new Color(245, 246, 250));

        btnNuevo    = GUIUtils.crearBoton("Nuevo",    new Color(52, 152, 219));
        btnGuardar  = GUIUtils.crearBoton("Guardar",  new Color(39, 174, 96));
        btnEliminar = GUIUtils.crearBoton("Eliminar", new Color(231, 76, 60));
        btnCancelar = GUIUtils.crearBoton("Cancelar", new Color(149, 165, 166));

        btnEliminar.setEnabled(false);

        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCancelar.addActionListener(e -> limpiarFormulario());

        panel.add(btnNuevo);
        panel.add(btnGuardar);
        panel.add(btnEliminar);
        panel.add(btnCancelar);
        return panel;
    }

    private void actualizarVisibilidadPrioridad() {
        boolean urgente = "Urgente".equals(cmbTipo.getSelectedItem());
        lblPrioridad.setVisible(urgente);
        spnPrioridad.setVisible(urgente);
    }

    void refrescarCombos() {
        cmbPaciente.removeAllItems();
        for (Paciente p : recepcionista.listarPacientesOrdenadosPorApellido()) {
            cmbPaciente.addItem(new ItemCombo<>(p, p.getApellido() + ", " + p.getNombre() + " (DNI: " + p.getDni() + ")"));
        }

        cmbOdontologo.removeAllItems();
        for (Odontologo o : recepcionista.listarOdontologos()) {
            String tipo = (o instanceof Ortodoncista) ? "Ortod." : "Endod.";
            cmbOdontologo.addItem(new ItemCombo<>(o, o.getApellido() + ", " + o.getNombre() + " [" + tipo + "] Mat: " + o.getMatricula()));
        }
    }

    // SwingWorker carga los turnos en segundo plano para no bloquear el EDT
    void cargarTabla() {
        lblCargando.setVisible(true);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Turno>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Turno> doInBackground() {
                List<Turno> turnos = recepcionista.listarTurnos();
                turnos.sort((a, b) -> {
                    int cmp = a.getFecha().compareTo(b.getFecha());
                    return cmp != 0 ? cmp : a.getHora().compareTo(b.getHora());
                });
                return turnos;
            }

            @Override
            protected void done() {
                try {
                    List<Turno> turnos = get();
                    for (Turno t : turnos) {
                        String tipo = (t instanceof TurnoUrgente) ? "Urgente" : "Control";
                        String prioridad = (t instanceof TurnoUrgente) ? String.valueOf(((TurnoUrgente) t).getPrioridad()) : "-";
                        modeloTabla.addRow(new Object[]{
                            t.getId(), tipo,
                            t.getPaciente().getApellido() + ", " + t.getPaciente().getNombre(),
                            t.getOdontologo().getApellido() + ", " + t.getOdontologo().getNombre(),
                            t.getFecha().toString(),
                            t.getHora().toString(),
                            prioridad,
                            t.getEstado().toString()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PanelTurnos.this, "Error al cargar turnos: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    lblCargando.setVisible(false);
                }
            }
        };
        worker.execute();
    }

    @SuppressWarnings("unchecked")
    private void cargarEnFormulario(int fila) {
        idSeleccionado = (Long) modeloTabla.getValueAt(fila, 0);
        try {
            Turno t = recepcionista.buscarTurno(idSeleccionado);

            cmbTipo.setSelectedItem((t instanceof TurnoUrgente) ? "Urgente" : "Control");
            txtFecha.setText(t.getFecha().toString());
            txtHora.setText(t.getHora().toString());
            cmbEstado.setSelectedItem(t.getEstado());
            if (t instanceof TurnoUrgente) {
                spnPrioridad.setValue(((TurnoUrgente) t).getPrioridad());
            }

            // Select matching paciente in combo
            for (int i = 0; i < cmbPaciente.getItemCount(); i++) {
                ItemCombo<Paciente> item = (ItemCombo<Paciente>) cmbPaciente.getItemAt(i);
                if (item.getValor().getId().equals(t.getPaciente().getId())) {
                    cmbPaciente.setSelectedIndex(i);
                    break;
                }
            }

            // Select matching odontologo in combo
            for (int i = 0; i < cmbOdontologo.getItemCount(); i++) {
                ItemCombo<Odontologo> item = (ItemCombo<Odontologo>) cmbOdontologo.getItemAt(i);
                if (item.getValor().getId().equals(t.getOdontologo().getId())) {
                    cmbOdontologo.setSelectedIndex(i);
                    break;
                }
            }

            btnEliminar.setEnabled(true);
            resetBordes();
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void guardar() {
        if (!validar()) return;
        try {
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            LocalTime hora  = LocalTime.parse(txtHora.getText().trim());

            ItemCombo<Paciente>   itemP = (ItemCombo<Paciente>)   cmbPaciente.getSelectedItem();
            ItemCombo<Odontologo> itemO = (ItemCombo<Odontologo>) cmbOdontologo.getSelectedItem();

            if (itemP == null || itemO == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un paciente y un odontólogo.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Paciente   paciente   = itemP.getValor();
            Odontologo odontologo = itemO.getValor();

            Turno t;
            if ("Urgente".equals(cmbTipo.getSelectedItem())) {
                int prioridad = (Integer) spnPrioridad.getValue();
                t = new TurnoUrgente(idSeleccionado, paciente, odontologo, fecha, hora, prioridad);
            } else {
                t = new TurnoControl(idSeleccionado, paciente, odontologo, fecha, hora);
            }
            t.setEstado((EstadoTurno) cmbEstado.getSelectedItem());

            if (idSeleccionado == null) {
                recepcionista.crearTurno(t);
                JOptionPane.showMessageDialog(this, "Turno creado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                recepcionista.actualizarTurno(t);
                JOptionPane.showMessageDialog(this, "Turno actualizado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
            limpiarFormulario();
            cargarTabla();
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado == null) return;
        int conf = JOptionPane.showConfirmDialog(
            this,
            "¿Desea eliminar el turno seleccionado?\nEsta acción no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (conf == JOptionPane.YES_OPTION) {
            try {
                recepcionista.eliminarTurno(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Turno eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            } catch (ClinicaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validar() {
        boolean ok = true;
        resetBordes();

        if (!esFechaValida(txtFecha.getText())) { marcarError(txtFecha); ok = false; }
        if (!esHoraValida(txtHora.getText()))   { marcarError(txtHora);  ok = false; }

        if (cmbPaciente.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay pacientes registrados. Agregue un paciente primero.", "Sin pacientes", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cmbOdontologo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay odontólogos registrados. Agregue un odontólogo primero.", "Sin odontólogos", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!ok) {
            JOptionPane.showMessageDialog(this,
                "Corrija los campos marcados en rojo.\n- Fecha: yyyy-MM-dd\n- Hora: HH:mm",
                "Validación", JOptionPane.WARNING_MESSAGE);
        }
        return ok;
    }

    private boolean esFechaValida(String texto) {
        try { LocalDate.parse(texto.trim()); return true; }
        catch (DateTimeParseException e) { return false; }
    }

    private boolean esHoraValida(String texto) {
        try { LocalTime.parse(texto.trim()); return true; }
        catch (DateTimeParseException e) { return false; }
    }

    private void marcarError(JTextField campo) {
        campo.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 2));
    }

    private void resetBordes() {
        txtFecha.setBorder(borderNormal);
        txtHora.setBorder(borderNormal);
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        txtFecha.setText("");
        txtHora.setText("");
        cmbTipo.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        spnPrioridad.setValue(3);
        if (cmbPaciente.getItemCount() > 0)   cmbPaciente.setSelectedIndex(0);
        if (cmbOdontologo.getItemCount() > 0) cmbOdontologo.setSelectedIndex(0);
        resetBordes();
        tabla.clearSelection();
        btnEliminar.setEnabled(false);
    }

    // Generic combo item wrapper
    static class ItemCombo<T> {
        private final T valor;
        private final String texto;
        ItemCombo(T valor, String texto) { this.valor = valor; this.texto = texto; }
        T getValor() { return valor; }
        @Override public String toString() { return texto; }
    }
}
