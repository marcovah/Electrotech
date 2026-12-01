package com.electrotech.dao;

import com.electrotech.model.DetalleVenta;
import com.electrotech.model.Venta;
import com.electrotech.model.VentaResumen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private String ultimoMensaje = "";

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }

    public boolean registrarVenta(Venta venta) {
        String sqlVenta = "INSERT INTO Venta (IdUsuario, Total) VALUES (?, ?)";
        String sqlDetalle = "INSERT INTO DetalleVenta (IdVenta, IdComponente, Cantidad, PrecioUnitario, Subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE Componente SET StockActual = StockActual - ? WHERE IdComponente = ? AND StockActual >= ?";
        String sqlCheckMin = "SELECT Nombre, StockActual, StockMinimo FROM Componente WHERE IdComponente = ?";

        Connection conn = null;
        List<String> alertasStockBajo = new ArrayList<>();

        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psVenta.setInt(1, venta.getIdUsuario());
                psVenta.setDouble(2, venta.getTotal());
                psVenta.executeUpdate();

                try (ResultSet rsKeys = psVenta.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        venta.setIdVenta(rsKeys.getInt(1));
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la venta generada.");
                    }
                }
            }

            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock);
                 PreparedStatement psCheck = conn.prepareStatement(sqlCheckMin)) {

                for (DetalleVenta det : venta.getDetalles()) {
                    psStock.setInt(1, det.getCantidad());
                    psStock.setInt(2, det.getIdComponente());
                    psStock.setInt(3, det.getCantidad());

                    if (psStock.executeUpdate() == 0) {
                        conn.rollback();
                        ultimoMensaje = "Stock insuficiente en SQL Server para: " + det.getNombreComponente();
                        return false;
                    }

                    psDetalle.setInt(1, venta.getIdVenta());
                    psDetalle.setInt(2, det.getIdComponente());
                    psDetalle.setInt(3, det.getCantidad());
                    psDetalle.setDouble(4, det.getPrecioUnitario());
                    psDetalle.setDouble(5, det.getSubtotal());
                    psDetalle.executeUpdate();

                    psCheck.setInt(1, det.getIdComponente());
                    try (ResultSet rsCheck = psCheck.executeQuery()) {
                        if (rsCheck.next()) {
                            int stockActual = rsCheck.getInt("StockActual");
                            int stockMinimo = rsCheck.getInt("StockMinimo");
                            if (stockActual <= stockMinimo) {
                                alertasStockBajo.add(rsCheck.getString("Nombre") +
                                        " (Stock: " + stockActual + " / Mín: " + stockMinimo + ")");
                            }
                        }
                    }
                }
            }

            conn.commit();

            StringBuilder msg = new StringBuilder();
            msg.append("Venta N° ").append(venta.getIdVenta())
                    .append(" registrada por S/ ").append(String.format("%.2f", venta.getTotal()));
            if (!alertasStockBajo.isEmpty()) {
                msg.append("\n\nAlerta de stock mínimo alcanzado:\n• ")
                        .append(String.join("\n• ", alertasStockBajo));
            }
            ultimoMensaje = msg.toString();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            ultimoMensaje = "Error SQL: " + e.getMessage();
            System.err.println("Error al registrar venta: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<VentaResumen> listarVentas() {
        List<VentaResumen> historial = new ArrayList<>();
        String sql = "SELECT v.IdVenta, CONVERT(VARCHAR(16), v.FechaVenta, 120) AS FechaVenta, " +
                "u.Username AS Vendedor, v.Total " +
                "FROM Venta v INNER JOIN Usuario u ON v.IdUsuario = u.IdUsuario " +
                "ORDER BY v.IdVenta DESC";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                historial.add(new VentaResumen(
                        rs.getInt("IdVenta"),
                        rs.getString("FechaVenta"),
                        rs.getString("Vendedor"),
                        rs.getDouble("Total")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar historial de ventas: " + e.getMessage());
        }
        return historial;
    }

    public List<DetalleVenta> listarDetallesPorVenta(int idVenta) {
        List<DetalleVenta> detalles = new ArrayList<>();
        String sql = "SELECT d.IdComponente, c.Nombre, d.Cantidad, d.PrecioUnitario " +
                "FROM DetalleVenta d INNER JOIN Componente c ON d.IdComponente = c.IdComponente " +
                "WHERE d.IdVenta = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleVenta(
                            rs.getInt("IdComponente"),
                            rs.getString("Nombre"),
                            rs.getInt("Cantidad"),
                            rs.getDouble("PrecioUnitario")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar detalles de venta: " + e.getMessage());
        }
        return detalles;
    }
}