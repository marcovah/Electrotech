package com.electrotech.dao;

import com.electrotech.model.Componente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComponenteDAO {

    public List<Componente> listarDisponibles() {
        return consultarComponentes("SELECT IdComponente, Nombre, Categoria, Precio, StockActual, StockMinimo " +
                "FROM Componente WHERE StockActual > 0 ORDER BY Nombre ASC");
    }

    public List<Componente> listarTodos() {
        return consultarComponentes("SELECT IdComponente, Nombre, Categoria, Precio, StockActual, StockMinimo " +
                "FROM Componente ORDER BY IdComponente ASC");
    }

    private List<Componente> consultarComponentes(String sql) {
        List<Componente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Componente(
                        rs.getInt("IdComponente"),
                        rs.getString("Nombre"),
                        rs.getString("Categoria"),
                        rs.getDouble("Precio"),
                        rs.getInt("StockActual"),
                        rs.getInt("StockMinimo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar componentes: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertar(Componente c) {
        String sql = "INSERT INTO Componente (Nombre, Categoria, Precio, StockActual, StockMinimo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getCategoria());
            ps.setDouble(3, c.getPrecio());
            ps.setInt(4, c.getStockActual());
            ps.setInt(5, c.getStockMinimo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar componente: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Componente c) {
        String sql = "UPDATE Componente SET Nombre = ?, Categoria = ?, Precio = ?, StockActual = ?, StockMinimo = ? " +
                "WHERE IdComponente = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getCategoria());
            ps.setDouble(3, c.getPrecio());
            ps.setInt(4, c.getStockActual());
            ps.setInt(5, c.getStockMinimo());
            ps.setInt(6, c.getIdComponente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar componente: " + e.getMessage());
            return false;
        }
    }
}