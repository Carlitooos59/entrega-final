package org.example.gui;

import org.example.exception.ClinicaException;
import org.example.model.Endodoncista;
import org.example.model.Odontologo;
import org.example.model.Ortodoncista;
import org.example.service.Recepcionista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class PanelOdontologos extends JPanel {

    private final Recepcionista recepcionista;

    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JComboBox<String> cmbTipo;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtMatricula;

    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnCancelar;

    private Border borderNormal;
    private Long idSeleccionado = null;

    public PanelOdontologos(Recepcionista recepcionista) {
        this.recepcionista = recepcionista;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        setBackground(new Color(245, 246, 250));
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        JLabel lblTitulo = new JLabel("Gestión de Odontólogos");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(44, 62, 80));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(lblTitulo, BorderLayout.NORTH);

        String[] columnas = {"ID", "Especialidad", "Nombre", "Apellido", "Matrícula"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        GUIUtils.configurarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(120);

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0) cargarEnFormulario(fila);
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        scroll.setPreferredSize(new Dimension(0, 260));

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(new Color(245, 246, 250));
        JLabel lblTabla = new JLabel("Listado de odontólogos registrados");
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
            "Datos del Odontólogo",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 13),
            new Color(44, 62, 80)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipo      = new JComboBox<>(new String[]{"Ortodoncista", "Endodoncista"});
        txtNombre    = new JTextField(16);
        txtApellido  = new JTextField(16);
        txtMatricula = new JTextField(12);

        cmbTipo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtApellido.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtMatricula.setFont(new Font("SansSerif", Font.PLAIN, 13));

        borderNormal = txtNombre.getBorder();

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Especialidad: *"), gbc);
        gbc.gridx = 1; form.add(cmbTipo, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Nombre: *"), gbc);
        gbc.gridx = 1; form.add(txtNombre, gbc);
        gbc.gridx = 2; form.add(new JLabel("Apellido: *"), gbc);
        gbc.gridx = 3; form.add(txtApellido, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Matrícula: *"), gbc);
        gbc.gridx = 1; form.add(txtMatricula, gbc);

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

    void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Odontologo> lista = recepcionista.listarOdontologos();
        for (Odontologo o : lista) {
            String tipo = (o instanceof Ortodoncista) ? "Ortodoncista" : "Endodoncista";
            modeloTabla.addRow(new Object[]{
                o.getId(),
                tipo,
                o.getNombre(),
                o.getApellido(),
                o.getMatricula()
            });
        }
    }

    private void cargarEnFormulario(int fila) {
        idSeleccionado = (Long) modeloTabla.getValueAt(fila, 0);
        String tipo = (String) modeloTabla.getValueAt(fila, 1);
        cmbTipo.setSelectedItem(tipo);
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 2));
        txtApellido.setText((String) modeloTabla.getValueAt(fila, 3));
        txtMatricula.setText((String) modeloTabla.getValueAt(fila, 4));
        btnEliminar.setEnabled(true);
        resetBordes();
    }

    private void guardar() {
        if (!validar()) return;
        try {
            String nombre    = txtNombre.getText().trim();
            String apellido  = txtApellido.getText().trim();
            String matricula = txtMatricula.getText().trim();
            String tipo = (String) cmbTipo.getSelectedItem();

            Odontologo o;
            if ("Ortodoncista".equals(tipo)) {
                o = new Ortodoncista(idSeleccionado, nombre, apellido, matricula);
            } else {
                o = new Endodoncista(idSeleccionado, nombre, apellido, matricula);
            }

            if (idSeleccionado == null) {
                recepcionista.crearOdontologo(o);
                JOptionPane.showMessageDialog(this, "Odontólogo creado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                recepcionista.actualizarOdontologo(o);
                JOptionPane.showMessageDialog(this, "Odontólogo actualizado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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
            "¿Desea eliminar al odontólogo seleccionado?\nEsta acción no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (conf == JOptionPane.YES_OPTION) {
            try {
                recepcionista.eliminarOdontologo(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Odontólogo eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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

        if (txtNombre.getText().trim().isEmpty())    { marcarError(txtNombre);    ok = false; }
        if (txtApellido.getText().trim().isEmpty())  { marcarError(txtApellido);  ok = false; }
        if (txtMatricula.getText().trim().isEmpty()) { marcarError(txtMatricula); ok = false; }

        if (!ok) {
            JOptionPane.showMessageDialog(this,
                "Corrija los campos marcados en rojo.\n* Todos los campos son obligatorios.",
                "Validación", JOptionPane.WARNING_MESSAGE);
        }
        return ok;
    }

    private void marcarError(JTextField campo) {
        campo.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 2));
    }

    private void resetBordes() {
        txtNombre.setBorder(borderNormal);
        txtApellido.setBorder(borderNormal);
        txtMatricula.setBorder(borderNormal);
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        txtNombre.setText("");
        txtApellido.setText("");
        txtMatricula.setText("");
        cmbTipo.setSelectedIndex(0);
        resetBordes();
        tabla.clearSelection();
        btnEliminar.setEnabled(false);
    }
}
