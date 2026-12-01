package com.electrotech.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final Properties props = new Properties();

    static {
        java.nio.file.Path externo = java.nio.file.Paths.get("config.properties");
        try (InputStream input = java.nio.file.Files.exists(externo)
                ? java.nio.file.Files.newInputStream(externo)
                : ConexionBD.class.getResourceAsStream("/config.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            System.err.println("Error al leer config.properties: " + e.getMessage());
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        String url = props.getProperty("db.url",
                "jdbc:sqlserver://localhost:1433;databaseName=ElectroTechDB;encrypt=true;trustServerCertificate=true;");
        String user = props.getProperty("db.user", "sa");
        String password = props.getProperty("db.password", "ElectroTech2026");
        return DriverManager.getConnection(url, user, password);
    }

    public static Connection getConnection() throws SQLException {
        return obtenerConexion();
    }
}