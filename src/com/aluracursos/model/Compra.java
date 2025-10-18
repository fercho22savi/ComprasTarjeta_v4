package com.aluracursos.model;

public class Compra {
    private String descripcion;
    private int cantidad;
    private double precioUnitario;

    public Compra(String descripcion, int cantidad, double precioUnitario) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getTotal() {
        return cantidad * precioUnitario;
    }

    // ✅ Método adicional para compatibilidad con PDFGenerator
    public double getMonto() {
        return getTotal();
    }

    public void sumarCantidad(int extraCantidad) {
        this.cantidad += extraCantidad;
    }

    public void actualizarPrecio(double nuevoPrecio) {
        this.precioUnitario = nuevoPrecio;
    }
}
