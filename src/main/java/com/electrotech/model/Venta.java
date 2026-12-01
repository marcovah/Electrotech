package com.electrotech.model;

import java.util.ArrayList;
import java.util.List;

public class Venta {
    private int idVenta;
    private int idUsuario;
    private double total;
    private List<DetalleVenta> detalles = new ArrayList<>();

    public Venta(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        this.detalles.add(detalle);
        this.total += detalle.getSubtotal();
    }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }
    public int getIdUsuario() { return idUsuario; }
    public double getTotal() { return total; }
    public List<DetalleVenta> getDetalles() { return detalles; }
}
