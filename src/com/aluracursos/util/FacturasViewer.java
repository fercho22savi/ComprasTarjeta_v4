package com.aluracursos.util;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class FacturasViewer {
    public static void verFacturas() {
        try {
            File folder = new File("facturas");
            if (!folder.exists() || folder.listFiles() == null) {
                JOptionPane.showMessageDialog(null, "No hay facturas generadas todavía.");
                return;
            }
            Desktop.getDesktop().open(folder);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al abrir la carpeta de facturas: " + e.getMessage());
        }
    }
}
