package com.electrotech.controller;

import com.electrotech.dao.UsuarioDAO;
import com.electrotech.model.Usuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void iniciarSesion() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Ingresa tu usuario y contraseña.");
            return;
        }

        Usuario usuario = usuarioDAO.autenticar(username, password);
        if (usuario == null) {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtPassword.clear();
            return;
        }

        abrirModuloVentas(usuario);
    }

    private void abrirModuloVentas(Usuario usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/VentaView.fxml"));
            Parent root = loader.load();

            VentaController ventaController = loader.getController();
            ventaController.setUsuarioActual(usuario);

            Stage stage = (Stage) txtUsername.getScene().getWindow();
            stage.setTitle("ElectroTech - Ventas | Usuario: " + usuario.getUsername() + " (" + usuario.getRol() + ")");
            stage.setScene(new Scene(root, 860, 600));
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (IOException e) {
            lblError.setText("No se pudo cargar la ventana de ventas: " + e.getMessage());
            e.printStackTrace();
        }
    }
}