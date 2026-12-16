package com.quizassistant_python.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/quizassistant_python";
    private static final String USER     = "root";
    private static final String PASSWORD = "";  // Ton mot de passe XAMPP (vide par défaut)

    private static Connection connection = null;

    // Singleton — une seule connexion partagée
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connexion MySQL réussie !");
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Connexion fermée.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}