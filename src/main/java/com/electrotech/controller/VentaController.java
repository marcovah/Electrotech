package com.electrotech.controller;

import com.electrotech.dao.ComponenteDAO;
import com.electrotech.dao.VentaDAO;
import com.electrotech.model.Componente;
import com.electrotech.model.DetalleVenta;
import com.electrotech.model.Usuario;
import com.electrotech.model.Venta;
import com.electrotech.model.VentaResumen;
import com.electrotech.util.TicketGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class VentaController {

    @FXML private Label lblUsuarioActivo;
    @FXML private Tab tabInventario;

    // --- PESTAÑA 1: PUNTO DE VENTA ---
    @FXML private ComboBox<Componente> cmbComponente;
    @FXML private TextField txtCantidad;
    @FXML private Label lblInfoProducto;
    @FXML private TableView<DetalleVenta> tblDetalles;
    @FXML private TableColumn<DetalleVenta, Integer> colId;
    @FXML private TableColumn<DetalleVenta, String> colNombre;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colPrecio;
    @FXML private TableColumn<DetalleVenta, Double> colSubtotal;
    @FXML private Label lblTotal;

    // --- PESTAÑA 2: GESTIÓN DE INVENTARIO ---
    @FXML private TextField txtInvNombre;
    @FXML private TextField txtInvCategoria;
    @FXML private TextField txtInvPrecio;
    @FXML private TextField txtInvStock;
    @FXML private TextField txtInvStockMin;
    @FXML private TextField txtBuscarInventario;
    @FXML private Label lblResumenInventario;
    @FXML private TableView<Componente> tblInventario;
    @FXML private TableColumn<Componente, Integer> colInvId;
    @FXML private TableColumn<Componente, String> colInvNombre;
    @FXML private TableColumn<Componente, String> colInvCategoria;
    @FXML private TableColumn<Componente, Double> colInvPrecio;
    @FXML private TableColumn<Componente, Integer> colInvStock;
    @FXML private TableColumn<Componente, Integer> colInvStockMin;

    // --- PESTAÑA 3: HISTORIAL DE VENTAS ---
    @FXML private Label lblTotalHistorico;
    @FXML private TableView<VentaResumen> tblHistorialVentas;
    @FXML private TableColumn<VentaResumen, Integer> colHistId;
    @FXML private TableColumn<VentaResumen, String> colHistFecha;
    @FXML private TableColumn<VentaResumen, String> colHistVendedor;
    @FXML private TableColumn<VentaResumen, Double> colHistTotal;
    @FXML private TableView<DetalleVenta> tblHistorialDetalles;
    @FXML private TableColumn<DetalleVenta, Integer> colHistDetId;
    @FXML private TableColumn<DetalleVenta, String> colHistDetNombre;
    @FXML private TableColumn<DetalleVenta, Integer> colHistDetCant;
    @FXML private TableColumn<DetalleVenta, Double> colHistDetPrecio;
    @FXML private TableColumn<DetalleVenta, Double> colHistDetSub;

    private final ObservableList<DetalleVenta> listaDetalles = FXCollections.observableArrayList();
    private final ObservableList<Componente> listaInventarioMaster = FXCollections.observableArrayList();
    private FilteredList<Componente> listaInventarioFiltrada;

    private final ComponenteDAO componenteDAO = new ComponenteDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private Usuario usuarioActual;

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        if (usuario != null) {
            if (lblUsuarioActivo != null) {
                lblUsuarioActivo.setText("Usuario: " + usuario.getUsername() + " (" + usuario.getRol() + ")");
            }
            boolean esAdmin = "Administrador".equalsIgnoreCase(usuario.getRol())
                    || "Admin".equalsIgnoreCase(usuario.getRol());
            if (tabInventario != null) {
                tabInventario.setDisable(!esAdmin);
            }
        }
    }

    @FXML
    public void initialize() {
        // Configurar columnas Pestaña 1 (Ventas)
        colId.setCellValueFactory(new PropertyValueFactory<>("idComponente"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreComponente"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tblDetalles.setItems(listaDetalles);
        cmbComponente.setOnAction(e -> actualizarInfoSeleccion());

        // Configurar columnas Pestaña 2 (Inventario)
        colInvId.setCellValueFactory(new PropertyValueFactory<>("idComponente"));
        colInvNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colInvCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colInvPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colInvStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));
        colInvStockMin.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));

        configurarBuscadorYAlertasInventario();

        tblInventario.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtInvNombre.setText(newSel.getNombre());
                txtInvCategoria.setText(newSel.getCategoria());
                txtInvPrecio.setText(String.valueOf(newSel.getPrecio()));
                txtInvStock.setText(String.valueOf(newSel.getStockActual()));
                txtInvStockMin.setText(String.valueOf(newSel.getStockMinimo()));
            }
        });

        // Configurar columnas Pestaña 3 (Historial)
        colHistId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        colHistFecha.setCellValueFactory(new PropertyValueFactory<>("fechaVenta"));
        colHistVendedor.setCellValueFactory(new PropertyValueFactory<>("vendedor"));
        colHistTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        colHistDetId.setCellValueFactory(new PropertyValueFactory<>("idComponente"));
        colHistDetNombre.setCellValueFactory(new PropertyValueFactory<>("nombreComponente"));
        colHistDetCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colHistDetPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colHistDetSub.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        tblHistorialVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblHistorialDetalles.setItems(FXCollections.observableArrayList(
                        ventaDAO.listarDetallesPorVenta(newSel.getIdVenta())));
            }
        });

        cargarCatalogoComponentes();
        cargarTablaInventario();
        cargarHistorialVentas();
    }

    private void configurarBuscadorYAlertasInventario() {
        listaInventarioFiltrada = new FilteredList<>(listaInventarioMaster, p -> true);

        txtBuscarInventario.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            listaInventarioFiltrada.setPredicate(comp -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return comp.getNombre().toLowerCase().contains(filtro)
                        || comp.getCategoria().toLowerCase().contains(filtro)
                        || String.valueOf(comp.getIdComponente()).equals(filtro);
            });
            actualizarResumenInventario();
        });

        SortedList<Componente> listaOrdenada = new SortedList<>(listaInventarioFiltrada);
        listaOrdenada.comparatorProperty().bind(tblInventario.comparatorProperty());
        tblInventario.setItems(listaOrdenada);

        tblInventario.setRowFactory(tv -> {
            TableRow<Componente> row = new TableRow<>() {
                @Override
                protected void updateItem(Componente item, boolean empty) {
                    super.updateItem(item, empty);
                    aplicarEstiloStockFila(this, item, empty);
                }
            };
            row.selectedProperty().addListener((obs, wasSelected, isNowSelected) ->
                    aplicarEstiloStockFila(row, row.getItem(), row.isEmpty()));
            return row;
        });
    }

    private void aplicarEstiloStockFila(TableRow<Componente> row, Componente item, boolean empty) {
        if (empty || item == null || row.isSelected()) {
            row.setStyle("");
        } else if (item.getStockActual() == 0) {
            row.setStyle("-fx-background-color: #fecaca; -fx-font-weight: bold;");
        } else if (item.getStockActual() <= item.getStockMinimo()) {
            row.setStyle("-fx-background-color: #fef3c7; -fx-font-weight: bold;");
        } else {
            row.setStyle("");
        }
    }

    // ==================== LÓGICA PESTAÑA 1: VENTAS ====================

    private void cargarCatalogoComponentes() {
        cmbComponente.setItems(FXCollections.observableArrayList(componenteDAO.listarDisponibles()));
        lblInfoProducto.setText("Selecciona un producto para ver su precio unitario y stock disponible.");
    }

    private void actualizarInfoSeleccion() {
        Componente seleccionado = cmbComponente.getValue();
        if (seleccionado != null) {
            lblInfoProducto.setText(String.format("Categoría: %s | Precio Unit.: S/ %.2f | Stock disponible: %d uds.",
                    seleccionado.getCategoria(), seleccionado.getPrecio(), seleccionado.getStockActual()));
            txtCantidad.requestFocus();
        }
    }

    @FXML
    private void agregarAlCarrito() {
        Componente seleccionado = cmbComponente.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Producto no seleccionado", "Elige un componente de la lista desplegable.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "Ingresa una cantidad mayor a 0.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato incorrecto", "La cantidad debe ser un número entero.");
            return;
        }

        DetalleVenta existente = listaDetalles.stream()
                .filter(d -> d.getIdComponente() == seleccionado.getIdComponente())
                .findFirst()
                .orElse(null);

        int cantidadEnCarrito = (existente != null) ? existente.getCantidad() : 0;
        if (cantidadEnCarrito + cantidad > seleccionado.getStockActual()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
                    "Solo hay " + seleccionado.getStockActual() + " unidades disponibles (ya tienes " + cantidadEnCarrito + " en el carrito).");
            return;
        }

        if (existente != null) {
            existente.agregarCantidad(cantidad);
            tblDetalles.refresh();
        } else {
            listaDetalles.add(new DetalleVenta(
                    seleccionado.getIdComponente(),
                    seleccionado.getNombre(),
                    cantidad,
                    seleccionado.getPrecio()
            ));
        }

        actualizarTotal();
        txtCantidad.clear();
    }

    @FXML
    private void quitarSeleccionado() {
        DetalleVenta seleccionado = tblDetalles.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Haz clic sobre una fila de la tabla para quitarla.");
            return;
        }
        listaDetalles.remove(seleccionado);
        actualizarTotal();
    }

    @FXML
    private void limpiarCarrito() {
        listaDetalles.clear();
        actualizarTotal();
    }

    @FXML
    private void confirmarVenta() {
        if (listaDetalles.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Carrito vacío", "Agrega al menos un componente antes de confirmar.");
            return;
        }

        int idUsuario = (usuarioActual != null) ? usuarioActual.getIdUsuario() : 1;
        Venta venta = new Venta(idUsuario);
        for (DetalleVenta detalle : listaDetalles) {
            venta.agregarDetalle(detalle);
        }

        if (ventaDAO.registrarVenta(venta)) {
            String mensajeFinal = ventaDAO.getUltimoMensaje();
            try {
                String rutaTicket = TicketGenerator.generarTicket(venta, usuarioActual);
                mensajeFinal += "\n\nTicket generado en:\n" + rutaTicket;
            } catch (IOException e) {
                mensajeFinal += "\n\n(No se pudo guardar el archivo .txt: " + e.getMessage() + ")";
            }

            mostrarAlerta(Alert.AlertType.INFORMATION, "Venta Registrada", mensajeFinal);
            listaDetalles.clear();
            actualizarTotal();
            cargarCatalogoComponentes();
            cargarTablaInventario();
            cargarHistorialVentas();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo registrar", ventaDAO.getUltimoMensaje());
        }
    }

    private void actualizarTotal() {
        double total = listaDetalles.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        lblTotal.setText(String.format("Total: S/ %.2f", total));
    }

    // ==================== LÓGICA PESTAÑA 2: INVENTARIO ====================

    private void cargarTablaInventario() {
        listaInventarioMaster.setAll(componenteDAO.listarTodos());
        tblInventario.refresh();
        actualizarResumenInventario();
    }

    private void actualizarResumenInventario() {
        if (lblResumenInventario == null || listaInventarioFiltrada == null) return;
        long stockBajo = listaInventarioMaster.stream()
                .filter(c -> c.getStockActual() <= c.getStockMinimo())
                .count();
        lblResumenInventario.setText(String.format("Mostrando %d de %d | Stock bajo/agotado: %d",
                listaInventarioFiltrada.size(), listaInventarioMaster.size(), stockBajo));
        lblResumenInventario.setStyle(stockBajo > 0
                ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #b45309;"
                : "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #16a34a;");
    }

    @FXML
    private void limpiarBusquedaInventario() {
        txtBuscarInventario.clear();
    }

    @FXML
    private void registrarComponente() {
        Componente nuevo = leerFormularioInventario(0);
        if (nuevo == null) return;

        if (componenteDAO.insertar(nuevo)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Componente Registrado", "Se agregó '" + nuevo.getNombre() + "' al inventario.");
            limpiarFormularioInventario();
            cargarTablaInventario();
            cargarCatalogoComponentes();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo registrar el componente.");
        }
    }

    @FXML
    private void actualizarComponente() {
        Componente seleccionado = tblInventario.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona primero un componente de la tabla inferior.");
            return;
        }

        Componente actualizado = leerFormularioInventario(seleccionado.getIdComponente());
        if (actualizado == null) return;

        if (componenteDAO.actualizar(actualizado)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Inventario Actualizado", "Se actualizaron los datos y el stock de '" + actualizado.getNombre() + "'.");
            limpiarFormularioInventario();
            cargarTablaInventario();
            cargarCatalogoComponentes();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo actualizar el componente.");
        }
    }

    @FXML
    private void limpiarFormularioInventario() {
        txtInvNombre.clear();
        txtInvCategoria.clear();
        txtInvPrecio.clear();
        txtInvStock.clear();
        txtInvStockMin.clear();
        tblInventario.getSelectionModel().clearSelection();
    }

    private Componente leerFormularioInventario(int idComponente) {
        String nombre = txtInvNombre.getText().trim();
        String categoria = txtInvCategoria.getText().trim();
        if (nombre.isEmpty() || categoria.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos vacíos", "Completa el nombre y la categoría del componente.");
            return null;
        }

        try {
            double precio = Double.parseDouble(txtInvPrecio.getText().trim());
            int stock = Integer.parseInt(txtInvStock.getText().trim());
            int stockMin = Integer.parseInt(txtInvStockMin.getText().trim());

            if (precio <= 0 || stock < 0 || stockMin < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Valores inválidos", "El precio debe ser mayor a 0 y el stock no puede ser negativo.");
                return null;
            }
            return new Componente(idComponente, nombre, categoria, precio, stock, stockMin);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato incorrecto", "Verifica que precio, stock y stock mínimo sean valores numéricos.");
            return null;
        }
    }

    // ==================== LÓGICA PESTAÑA 3: HISTORIAL ====================

    @FXML
    private void cargarHistorialVentas() {
        List<VentaResumen> ventas = ventaDAO.listarVentas();
        tblHistorialVentas.setItems(FXCollections.observableArrayList(ventas));
        tblHistorialDetalles.getItems().clear();

        double acumulado = ventas.stream().mapToDouble(VentaResumen::getTotal).sum();
        lblTotalHistorico.setText(String.format("Acumulado: S/ %.2f", acumulado));
    }

    @FXML
    private void exportarHistorialCSV() {
        List<VentaResumen> ventas = tblHistorialVentas.getItems();
        if (ventas == null || ventas.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin registros", "No hay ventas registradas para exportar.");
            return;
        }

        try {
            Path carpetaReportes = Paths.get("reportes");
            if (!Files.exists(carpetaReportes)) {
                Files.createDirectories(carpetaReportes);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path archivoCSV = carpetaReportes.resolve("Historial_Ventas_" + timestamp + ".csv");

            StringBuilder sb = new StringBuilder("\uFEFF");
            sb.append("N° Venta;Fecha y Hora;Vendedor;Total Cobrado (S/)\n");
            double acumulado = 0.0;
            for (VentaResumen v : ventas) {
                sb.append(String.format(Locale.US, "%d;%s;%s;%.2f\n",
                        v.getIdVenta(), v.getFechaVenta(), v.getVendedor(), v.getTotal()));
                acumulado += v.getTotal();
            }
            sb.append(String.format(Locale.US, ";;TOTAL ACUMULADO;%.2f\n", acumulado));

            Files.writeString(archivoCSV, sb.toString(), StandardCharsets.UTF_8);

            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(archivoCSV.toFile());
                }
            } catch (Exception ignored) {
            }

            mostrarAlerta(Alert.AlertType.INFORMATION, "Reporte Exportado",
                    "Historial exportado correctamente a:\n" + archivoCSV.toAbsolutePath());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al exportar", "No se pudo generar el archivo CSV: " + e.getMessage());
        }
    }

    // ==================== SESIÓN Y ALERTAS ====================

    @FXML
    private void cerrarSesion() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
            Stage stage = (Stage) lblUsuarioActivo.getScene().getWindow();
            stage.setTitle("ElectroTech - Iniciar Sesión");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo volver al inicio de sesión: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}