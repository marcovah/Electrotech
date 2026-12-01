package com.electrotech.util;

import com.electrotech.model.DetalleVenta;
import com.electrotech.model.Usuario;
import com.electrotech.model.Venta;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TicketGenerator {

    public static String generarTicket(Venta venta, Usuario usuario) throws IOException {
        Path carpetaTickets = Paths.get("tickets");
        if (!Files.exists(carpetaTickets)) {
            Files.createDirectories(carpetaTickets);
        }

        String nombreArchivo = String.format("Ticket_Venta_%04d.txt", venta.getIdVenta());
        Path rutaArchivo = carpetaTickets.resolve(nombreArchivo);

        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String vendedor = (usuario != null) ? usuario.getUsername() : "admin";

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("                 ELECTROTECH S.A.C.                 \n");
        sb.append("        Venta de Componentes Electrónicos           \n");
        sb.append("====================================================\n");
        sb.append(String.format("Comprobante N° : %04d\n", venta.getIdVenta()));
        sb.append("Fecha y Hora   : ").append(fechaHora).append("\n");
        sb.append("Atendido por   : ").append(vendedor).append("\n");
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-24s %5s %9s %11s\n", "PRODUCTO", "CANT", "P.UNIT", "SUBTOTAL"));
        sb.append("----------------------------------------------------\n");

        for (DetalleVenta det : venta.getDetalles()) {
            String nombre = det.getNombreComponente();
            if (nombre.length() > 24) {
                nombre = nombre.substring(0, 21) + "...";
            }
            sb.append(String.format("%-24s %5d %9.2f %11.2f\n",
                    nombre,
                    det.getCantidad(),
                    det.getPrecioUnitario(),
                    det.getSubtotal()));
        }

        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%39s S/ %8.2f\n", "TOTAL A PAGAR:", venta.getTotal()));
        sb.append("====================================================\n");
        sb.append("          ¡Gracias por su compra en ElectroTech!    \n");
        sb.append("====================================================\n");

        Files.writeString(rutaArchivo, sb.toString(), StandardCharsets.UTF_8);

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(rutaArchivo.toFile());
            }
        } catch (Exception ignored) {
            // Si el sistema no permite abrir el archivo automáticamente, igual queda guardado en disco
        }

        return rutaArchivo.toAbsolutePath().toString();
    }
}