package com.electrotech.model;

public class DetalleVenta {
    private int idComponente;
    private String nombreComponente;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;

    public DetalleVenta(int idComponente, String nombreComponente, int cantidad, double precioUnitario) {
        this.idComponente = idComponente;
        this.nombreComponente = nombreComponente;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = cantidad * precioUnitario;
    }

    public void agregarCantidad(int cantidadAdicional) {
        this.cantidad += cantidadAdicional;
        this.subtotal = this.cantidad * this.precioUnitario;
    }

    public int getIdComponente() { return idComponente; }
    public String getNombreComponente() { return nombreComponente; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
}