package org.example.main;

import org.example.gui.VentanaPrincipal;
import org.example.service.Recepcionista;
import org.example.repository.*;
import org.example.service.*;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        IServicioPaciente   sp = new ServicioPaciente(new RepositorioPaciente());
        IServicioOdontologo so = new ServicioOdontologo(new RepositorioOdontologo());
        IServicioTurno      st = new ServicioTurno(new RepositorioTurno());

        Recepcionista recepcionista = new Recepcionista(sp, so, st);

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal(recepcionista);
            ventana.setVisible(true);
        });
    }
}
