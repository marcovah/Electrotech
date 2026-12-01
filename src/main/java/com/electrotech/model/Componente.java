package com.electrotech.model;

public class Componente {
    private int idComponente;
    private String nombre;
    private String categoria;
    private double precio;
    private int stockActual;
    private int stockMinimo;

    public Componente(int idComponente, String nombre, String categoria, double precio, int stockActual, int stockMinimo) {
        this.idComponente = idComponente;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public int getIdComponente() { return idComponente; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }

    @Override
    public String toString() {
        return String.format("%s — S/ %.2f (Stock: %d)", nombre, precio, stockActual);
    }
}
