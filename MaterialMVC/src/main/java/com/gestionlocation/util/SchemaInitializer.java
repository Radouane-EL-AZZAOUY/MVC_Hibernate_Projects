package com.gestionlocation.util;

import com.gestionlocation.config.DbConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public final class SchemaInitializer {

    private static final String DB_NAME = "gestion_location";

    private SchemaInitializer() {}


    public static void ensureSchema() throws SQLException {
        String url = DbConfig.getUrl();
        String user = DbConfig.getUser();
        String password = DbConfig.getPassword();

        String serverUrl = buildServerUrl(url);

        try (Connection conn = DriverManager.getConnection(serverUrl, user, password);
             Statement st = conn.createStatement()) {
            st.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS " + DB_NAME +
                " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }

        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS client (" +
                "  id_client     INT AUTO_INCREMENT PRIMARY KEY," +
                "  nom           VARCHAR(100) NOT NULL," +
                "  prenom        VARCHAR(100) NOT NULL," +
                "  email         VARCHAR(255) NOT NULL," +
                "  telephone     VARCHAR(20)," +
                "  CONSTRAINT uq_client_email UNIQUE (email)" +
                ") ENGINE=InnoDB"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS materiel (" +
                "  id_materiel         INT AUTO_INCREMENT PRIMARY KEY," +
                "  nom                 VARCHAR(150) NOT NULL," +
                "  categorie           VARCHAR(100) NOT NULL," +
                "  quantite_disponible INT NOT NULL DEFAULT 0," +
                "  etat                ENUM('Disponible', 'Loué', 'Maintenance') NOT NULL DEFAULT 'Disponible'," +
                "  CONSTRAINT chk_quantite CHECK (quantite_disponible >= 0)" +
                ") ENGINE=InnoDB"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS location (" +
                "  id_location        INT AUTO_INCREMENT PRIMARY KEY," +
                "  id_client          INT NOT NULL," +
                "  id_materiel        INT NOT NULL," +
                "  date_location      DATE NOT NULL," +
                "  date_retour_prevue DATE NOT NULL," +
                "  date_retour_reelle DATE," +
                "  statut             ENUM('EN_COURS', 'RETOURNE', 'EN_RETARD') NOT NULL DEFAULT 'EN_COURS'," +
                "  CONSTRAINT fk_location_client   FOREIGN KEY (id_client)   REFERENCES client(id_client)   ON DELETE RESTRICT," +
                "  CONSTRAINT fk_location_materiel FOREIGN KEY (id_materiel) REFERENCES materiel(id_materiel) ON DELETE RESTRICT," +
                "  CONSTRAINT chk_dates_location CHECK (date_retour_prevue >= date_location)" +
                ") ENGINE=InnoDB"
            );

            createIndexIfNotExists(st, "location", "idx_location_client", "id_client");
            createIndexIfNotExists(st, "location", "idx_location_materiel", "id_materiel");
            createIndexIfNotExists(st, "location", "idx_location_statut", "statut");
            createIndexIfNotExists(st, "location", "idx_location_dates", "date_location, date_retour_prevue");
        }
    }


    private static String buildServerUrl(String url) {
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash < 0) {
            return url;
        }
        int q = url.indexOf('?', lastSlash);
        String params = (q > 0) ? url.substring(q) : "";
        return url.substring(0, lastSlash + 1) + params;
    }

    private static void createIndexIfNotExists(Statement st, String table, String indexName, String columns) throws SQLException {
        try {
            st.executeUpdate("CREATE INDEX " + indexName + " ON " + table + " (" + columns + ")");
        } catch (SQLException e) {
            // 1061 = Duplicate key name en MySQL : l'index existe déjà
            if (e.getErrorCode() != 1061) {
                throw e;
            }
        }
    }
}
