package com.gestionlocation;

import com.gestionlocation.util.DbConnection;
import com.gestionlocation.util.SchemaInitializer;
import com.gestionlocation.view.MainFrame;

import javax.swing.*;
import java.sql.SQLException;


public class Main {

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(DbConnection::closeSharedConnection));

        try {
            SchemaInitializer.ensureSchema();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Impossible d'initialiser la base de données.\nVérifiez MySQL et src/main/resources/db.properties.\n\n" + e.getMessage(),
                "Erreur base de données",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
