package org.example.gui;

import org.example.exception.ClinicaException;
import org.example.model.Domicilio;
import org.example.model.Paciente;
import org.example.service.Recepcionista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PanelPacientes extends JPanel {

    private final Recepcionista recepcionista;

    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtDni;
    private JTextField txtFechaAlta;
    private JTextField txtCalle;
    private JTextField txtNumero;
    private JTextField txtProvincia;
    private JTextField txtLocalidad;

    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnCancelar;

    private Border borderNormal;
    private Long idSeleccionado = null;

    public PanelPacientes(Recepcionista recepcionista) {
        this.recepcionista = recepcionista;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        setBackground(new Color(245, 246, 250));
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        JLabel lblTitulo = new JLabel("Gestión de Pacientes");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(44, 62, 80));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Table panel
        String[] columnas = {"ID", "Nombre", "Apellido", "DNI", "Fecha Alta", "Domicilio"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int col) { return col == 0 ? Long.class : String.class; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(26);
        tabla.setGridColor(new Color(220, 220, 220));
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(52, 73, 94));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(280);

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0) cargarEnFormulario(fila);
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        scroll.setPreferredSize(new Dimension(0, 240));

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(245, 246, 250));
        JLabel lblTabla = new JLabel("Listado de pacientes (ordenado por apellido)");
        lblTabla.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblTabla.setForeground(new Color(120, 120, 120));
        lblTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        panelTabla.add(lblTabla, BorderLayout.NORTH);
        panelTabla.add(scroll, BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        add(crearPanelFormulario(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelFormulario() {
        JPanel panelSur = new JPanel(new BorderLayout(8, 8));
        panelSur.setBackground(new Color(245, 246, 250));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            "Datos del Paciente",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 13),
            new Color(44, 62, 80)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNombre    = new JTextField(14);
        txtApellido  = new JTextField(14);
        txtDni       = new JTextField(10);
        txtFechaAlta = new JTextField(10);
        txtCalle     = new JTextField(14);
        txtNumero    = new JTextField(6);
        txtProvincia = new JTextField(14);
        txtLocalidad = new JTextField(14);

        txtFechaAlta.setToolTipText("Formato: yyyy-MM-dd  (ej: 2024-03-15)");

        borderNormal = txtNombre.getBorder();

        // Row 0
        addLabel(form, gbc, "Nombre: *", 0, 0);
        addField(form, gbc, txtNombre, 1, 0);
        addLabel(form, gbc, "Apellido: *", 2, 0);
        addField(form, gbc, txtApellido, 3, 0);
        addLabel(form, gbc, "DNI: *", 4, 0);
        addField(form, gbc, txtDni, 5, 0);

        // Row 1
        addLabel(form, gbc, "Fecha Alta: *", 0, 1);
        addField(form, gbc, txtFechaAlta, 1, 1);
        gbc.gridx = 2; gbc.gridy = 1;
        JLabel hint = new JLabel("(yyyy-MM-dd)");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(130, 130, 130));
        form.add(hint, gbc);

        // Separator label
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        JLabel lblDom = new JLabel("  Domicilio:");
        lblDom.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDom.setForeground(new Color(80, 100, 120));
        form.add(lblDom, gbc);
        gbc.gridwidth = 1;

        // Row 3
        addLabel(form, gbc, "Calle: *", 0, 3);
        addField(form, gbc, txtCalle, 1, 3);
        addLabel(form, gbc, "Número: *", 2, 3);
        addField(form, gbc, txtNumero, 3, 3);
        addLabel(form, gbc, "Provincia: *", 4, 3);
        addField(form, gbc, txtProvincia, 5, 3);

        // Row 4
        addLabel(form, gbc, "Localidad: *", 0, 4);
        addField(form, gbc, txtLocalidad, 1, 4);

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

    private void addLabel(JPanel form, GridBagConstraints gbc, String texto, int x, int y) {
        gbc.gridx = x; gbc.gridy = y;
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        form.add(lbl, gbc);
    }

    private void addField(JPanel form, GridBagConstraints gbc, JTextField campo, int x, int y) {
        gbc.gridx = x; gbc.gridy = y;
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        form.add(campo, gbc);
    }

    void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Paciente> pacientes = recepcionista.listarPacientesOrdenadosPorApellido();
        for (Paciente p : pacientes) {
            modeloTabla.addRow(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getApellido(),
                String.valueOf(p.getDni()),
                p.getFechaAlta().toString(),
                p.getDomicilio().toString()
            });
        }
    }

    private void cargarEnFormulario(int fila) {
        idSeleccionado = (Long) modeloTabla.getValueAt(fila, 0);
        try {
            Paciente p = recepcionista.buscarPaciente(idSeleccionado);
            txtNombre.setText(p.getNombre());
            txtApellido.setText(p.getApellido());
            txtDni.setText(String.valueOf(p.getDni()));
            txtFechaAlta.setText(p.getFechaAlta().toString());
            Domicilio d = p.getDomicilio();
            txtCalle.setText(d.getCalle());
            txtNumero.setText(String.valueOf(d.getNumero()));
            txtProvincia.setText(d.getProvincia());
            txtLocalidad.setText(d.getLocalidad());
            btnEliminar.setEnabled(true);
            resetBordes();
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardar() {
        if (!validar()) return;
        try {
            LocalDate fecha = LocalDate.parse(txtFechaAlta.getText().trim());
            int dni    = Integer.parseInt(txtDni.getText().trim());
            int numero = Integer.parseInt(txtNumero.getText().trim());
            Domicilio domicilio = new Domicilio(
                txtCalle.getText().trim(),
                numero,
                txtProvincia.getText().trim(),
                txtLocalidad.getText().trim()
            );
            Paciente p = new Paciente(
                idSeleccionado,
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                dni, fecha, domicilio
            );
            if (idSeleccionado == null) {
                recepcionista.crearPaciente(p);
                JOptionPane.showMessageDialog(this, "Paciente creado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                recepcionista.actualizarPaciente(p);
                JOptionPane.showMessageDialog(this, "Paciente actualizado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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
            "¿Desea eliminar al paciente seleccionado?\nEsta acción no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (conf == JOptionPane.YES_OPTION) {
            try {
                recepcionista.eliminarPaciente(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Paciente eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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

        if (txtNombre.getText().trim().isEmpty())    { marcarError(txtNombre);   ok = false; }
        if (txtApellido.getText().trim().isEmpty())  { marcarError(txtApellido); ok = false; }
        if (!esEnteroPositivo(txtDni.getText()))     { marcarError(txtDni);      ok = false; }
        if (!esFechaValida(txtFechaAlta.getText()))  { marcarError(txtFechaAlta); ok = false; }
        if (txtCalle.getText().trim().isEmpty())     { marcarError(txtCalle);    ok = false; }
        if (!esEnteroPositivo(txtNumero.getText()))  { marcarError(txtNumero);   ok = false; }
        if (txtProvincia.getText().trim().isEmpty()) { marcarError(txtProvincia); ok = false; }
        if (txtLocalidad.getText().trim().isEmpty()) { marcarError(txtLocalidad); ok = false; }

        if (!ok) {
            JOptionPane.showMessageDialog(this,
                "Corrija los campos marcados en rojo.\n* Todos los campos son obligatorios.",
                "Validación", JOptionPane.WARNING_MESSAGE);
        }
        return ok;
    }

    private boolean esEnteroPositivo(String texto) {
        try { return Integer.parseInt(texto.trim()) > 0; }
        catch (NumberFormatException e) { return false; }
    }

    private boolean esFechaValida(String texto) {
        try { LocalDate.parse(texto.trim()); return true; }
        catch (DateTimeParseException e) { return false; }
    }

    private void marcarError(JTextField campo) {
        campo.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 2));
    }

    private void resetBordes() {
        for (JTextField f : new JTextField[]{txtNombre, txtApellido, txtDni, txtFechaAlta,
                                              txtCalle, txtNumero, txtProvincia, txtLocalidad}) {
            f.setBorder(borderNormal);
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        for (JTextField f : new JTextField[]{txtNombre, txtApellido, txtDni, txtFechaAlta,
                                              txtCalle, txtNumero, txtProvincia, txtLocalidad}) {
            f.setText("");
            f.setBorder(borderNormal);
        }
        tabla.clearSelection();
        btnEliminar.setEnabled(false);
    }
}
