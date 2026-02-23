package com.gestionlocation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DbConfig {

    private static final String PROP_FILE = "db.properties";
    private static final String URL_KEY = "jdbc.url";
    private static final String USER_KEY = "jdbc.user";
    private static final String PASSWORD_KEY = "jdbc.password";

    private static String url;
    private static String user;
    private static String password;

    static {
        load();
    }

    private DbConfig() {}

    private static void load() {
        try (InputStream is = DbConfig.class.getClassLoader().getResourceAsStream(PROP_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Fichier " + PROP_FILE + " introuvable dans le classpath.");
            }
            Properties p = new Properties();
            p.load(is);
            url = p.getProperty(URL_KEY);
            user = p.getProperty(USER_KEY);
            password = p.getProperty(PASSWORD_KEY, "");
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger " + PROP_FILE, e);
        }
    }

    public static String getUrl() { return url; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
