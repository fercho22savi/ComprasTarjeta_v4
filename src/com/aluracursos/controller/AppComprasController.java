package com.aluracursos.controller;

import com.aluracursos.model.*;
import com.aluracursos.util.PDFGenerator;
import java.util.ArrayList;
import java.util.List;

public class AppComprasController {
    private final Tarjeta tarjeta;
    private final List<Compra> compras;

    public AppComprasController(Tarjeta tarjeta) {
        this.tarjeta = tarjeta;
        this.compras = new ArrayList<>();
    }

    public void agregarCompra(String descripcion, int cantidad, double precioUnitario) throws Exception {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del producto no puede estar vacía.");
        }
        if (cantidad <= 0 || precioUnitario <= 0) {
            throw new IllegalArgumentException("Cantidad y precio deben ser mayores a cero.");
        }

        double total = cantidad * precioUnitario;

        if (total > tarjeta.getSaldo()) {
            throw new SaldoInsuficienteException("Saldo insuficiente para esta compra.");
        }

        Compra existente = compras.stream()
                .filter(c -> c.getDescripcion().equalsIgnoreCase(descripcion))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.sumarCantidad(cantidad);
            existente.actualizarPrecio(precioUnitario);
        } else {
            compras.add(new Compra(descripcion, cantidad, precioUnitario));
        }

        tarjeta.descontar(total);
    }

    public List<Compra> getCompras() {
        return compras;
    }

    public double getSaldoRestante() {
        return tarjeta.getSaldo();
    }

    public void generarFacturaPDF() {
        double total = compras.stream().mapToDouble(Compra::getTotal).sum();
        PDFGenerator.generarFactura(tarjeta.getTitular(), total, compras);
    }
}
