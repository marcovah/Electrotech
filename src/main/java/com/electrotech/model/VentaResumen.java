package com.electrotech.model;

public class VentaResumen {
    private int idVenta;
    private String fechaVenta;
    private String vendedor;
    private double total;

    public VentaResumen(int idVenta, String fechaVenta, String vendedor, double total) {
        this.idVenta = idVenta;
        this.fechaVenta = fechaVenta;
        this.vendedor = vendedor;
        this.total = total;
    }

    public int getIdVenta() { return idVenta; }
    public String getFechaVenta() { return fechaVenta; }
    public String getVendedor() { return vendedor; }
    public double getTotal() { return total; }
}
