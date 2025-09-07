package com.mycompany.simuladordepatos;

import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/pepe?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "12345";

    public static void setupDatabase() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement()) {

            // Crear tablas
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS ComportamientoVuelo (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "nombre_comportamiento VARCHAR(50) NOT NULL UNIQUE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS ComportamientoGraznido (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "nombre_comportamiento VARCHAR(50) NOT NULL UNIQUE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Patos (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "tipo_pato VARCHAR(50) NOT NULL UNIQUE," +
                    "comportamiento_volar_id INT," +
                    "comportamiento_graznar_id INT," +
                    "FOREIGN KEY (comportamiento_volar_id) REFERENCES ComportamientoVuelo(id)," +
                    "FOREIGN KEY (comportamiento_graznar_id) REFERENCES ComportamientoGraznido(id))");

            // Insertar comportamientos base
            stmt.executeUpdate("INSERT IGNORE INTO ComportamientoVuelo (nombre_comportamiento) VALUES ('VolarAlto'),('NoVolar')");
            stmt.executeUpdate("INSERT IGNORE INTO ComportamientoGraznido (nombre_comportamiento) VALUES ('GraznarAlto'),('NoGraznar')");

            System.out.println("Base de datos inicializada correctamente.");

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private static int getId(Connection conn, String table, String nombre) throws SQLException {
        String q = "SELECT id FROM " + table + " WHERE nombre_comportamiento = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        return -1;
    }

    public static void insertOrUpdatePato(pato pato) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String tipo = pato.getClass().getSimpleName();
            int volarId = getId(conn, "ComportamientoVuelo", pato.comportamientoVolar.getClass().getSimpleName());
            int graznarId = getId(conn, "ComportamientoGraznido", pato.comportamientoGraznar.getClass().getSimpleName());

            String upsert = "INSERT INTO Patos (tipo_pato, comportamiento_volar_id, comportamiento_graznar_id) " +
                    "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE " +
                    "comportamiento_volar_id = VALUES(comportamiento_volar_id), " +
                    "comportamiento_graznar_id = VALUES(comportamiento_graznar_id)";

            try (PreparedStatement ps = conn.prepareStatement(upsert)) {
                ps.setString(1, tipo);
                ps.setInt(2, volarId);
                ps.setInt(3, graznarId);
                ps.executeUpdate();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
