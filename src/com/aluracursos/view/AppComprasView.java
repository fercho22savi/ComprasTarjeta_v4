package com.aluracursos.view;

import com.aluracursos.controller.AppComprasController;
import com.aluracursos.model.SaldoInsuficienteException;
import com.aluracursos.model.Tarjeta;
import com.aluracursos.util.FacturasViewer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AppComprasView extends JFrame {

    private AppComprasController controller;
    private final DefaultTableModel modeloTabla;
    private final JLabel saldoLabel;
    private final JTextField descripcionField, cantidadField, precioField;
    private Tarjeta tarjeta;

    public AppComprasView() {
        setTitle(" Sistema de Compras Empresarial");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        Font fuenteBase = new Font("Segoe UI", Font.PLAIN, 14);

        // 🔹 Entrada inicial de datos de tarjeta
        String titular = JOptionPane.showInputDialog(this, "Ingrese el nombre del titular:");
        double saldoInicial = Double.parseDouble(JOptionPane.showInputDialog(this, "Ingrese el saldo inicial de la tarjeta:"));
        tarjeta = new Tarjeta(titular, saldoInicial);
        controller = new AppComprasController(tarjeta);

        // 🔹 Panel de saldo
        JPanel topPanel = new JPanel();
        saldoLabel = new JLabel("Saldo disponible: $" + tarjeta.getSaldo());
        saldoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        saldoLabel.setForeground(new Color(0, 120, 0));
        topPanel.add(saldoLabel);

        //  Tabla
        modeloTabla = new DefaultTableModel(new Object[]{"Descripción", "Cantidad", "Precio", "Total"}, 0);
        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Historial de Compras"));

        //  Panel inferior
        JPanel bottomPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        descripcionField = new JTextField();
        cantidadField = new JTextField();
        precioField = new JTextField();

        JButton btnAgregar = crearBoton("Agregar compra", new Color(0, 120, 215));
        JButton btnFactura = crearBoton("Generar factura PDF", new Color(0, 150, 0));
        JButton btnVerFacturas = crearBoton("Ver facturas generadas", new Color(90, 90, 90));

        bottomPanel.add(new JLabel("Descripción:")); bottomPanel.add(descripcionField);
        bottomPanel.add(new JLabel("Cantidad:")); bottomPanel.add(cantidadField);
        bottomPanel.add(new JLabel("Precio unitario:")); bottomPanel.add(precioField);
        bottomPanel.add(btnAgregar); bottomPanel.add(btnFactura);
        bottomPanel.add(new JLabel("")); bottomPanel.add(btnVerFacturas);

        btnAgregar.addActionListener(this::agregarCompra);
        btnFactura.addActionListener(e -> controller.generarFacturaPDF());
        btnVerFacturas.addActionListener(e -> FacturasViewer.verFacturas());

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getModel().isPressed() ? color.darker() : color);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return btn;
    }

    private void agregarCompra(ActionEvent e) {
        try {
            String desc = descripcionField.getText();
            int cantidad = Integer.parseInt(cantidadField.getText());
            double precio = Double.parseDouble(precioField.getText());
            controller.agregarCompra(desc, cantidad, precio);

            modeloTabla.setRowCount(0);
            controller.getCompras().forEach(c ->
                    modeloTabla.addRow(new Object[]{c.getDescripcion(), c.getCantidad(), c.getPrecioUnitario(), c.getTotal()}));

            saldoLabel.setText("Saldo disponible: $" + controller.getSaldoRestante());
            descripcionField.setText(""); cantidadField.setText(""); precioField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese valores numéricos válidos.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppComprasView().setVisible(true));
    }
}
