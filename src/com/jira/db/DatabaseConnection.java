package com.jira.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Paramètres (Vérifiez si vous avez un mot de passe sur XAMPP, souvent c'est vide "")
    private static final String URL = "jdbc:mysql://localhost:3306/minijira_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Chargement du Driver qu'on a ajouté à Eclipse
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connexion Base de Données OK !");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Erreur de connexion (Vérifiez XAMPP et le fichier JAR)");
        }
        return connection;
    }
}