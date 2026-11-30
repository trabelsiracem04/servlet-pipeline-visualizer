package com.pipeline.dao;

import jakarta.servlet.ServletContext;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilitaire de connexion JDBC exploitant les paramètres globaux de ServletContext (web.xml).
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/servlet_pipeline_db?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Le pilote sera résolu via SPI si présent dans le classpath Tomcat/Maven
        }
    }

    private DBConnection() {
    }

    /**
     * Ouvre une connexion MySQL à partir des paramètres globaux déclarés dans ServletContext.
     */
    public static Connection getConnection(ServletContext context) throws SQLException {
        String url = getParam(context, "db.url", DEFAULT_URL);
        String user = getParam(context, "db.user", DEFAULT_USER);
        String password = getParam(context, "db.password", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static String getParam(ServletContext context, String key, String fallback) {
        if (context == null) {
            return fallback;
        }
        String value = context.getInitParameter(key);
        return value != null ? value : fallback;
    }
}
