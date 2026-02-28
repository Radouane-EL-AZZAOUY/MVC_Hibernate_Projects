package com.gestionlocation;

import com.gestionlocation.util.DbConnection;
import com.gestionlocation.util.SchemaInitializer;
import com.gestionlocation.view.fx.AppFX;

import javafx.application.Application;

import java.sql.SQLException;

/**
 * Entry point for the JavaFX UI.
 * For the legacy Swing UI, use {@link Main} instead.
 */
public class MainFX {

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(DbConnection::closeSharedConnection));

        try {
            SchemaInitializer.ensureSchema();
        } catch (SQLException e) {
            System.err.println("Impossible d'initialiser la base de données: " + e.getMessage());
            System.err.println("Vérifiez MySQL et src/main/resources/db.properties.");
            System.exit(1);
        }

        Application.launch(AppFX.class, args);
    }
}
