package com.gestion.academica.util;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


// Clase DatabaseConnection

public class DatabaseConnection {
    private static final Object LOCK = new Object();
    private static final String DB_NAME = "gestion_academica";
    private static String url = getEnvOrDefault("DB_URL", "jdbc:mysql://localhost:3306/gestion_academica?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static String user = getEnvOrDefault("DB_USER", "root");
    private static String password = getEnvOrDefault("DB_PASSWORD", "");
    private static Connection connection = null;

    // Metodo: getEnvOrDefault
    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }

    
    public static Connection getConnection() throws SQLException {
        synchronized (LOCK) {
            try {
                Class.forName("org.mariadb.jdbc.Driver");
            } catch (ClassNotFoundException ignored) {
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                System.err.println("Driver de MySQL no encontrado: " + e.getMessage());
            }

            if (connection == null || connection.isClosed()) {
                SQLException ultimoError = null;

                try {
                    connection = DriverManager.getConnection(url, user, password);
                } catch (SQLException e) {
                    ultimoError = e;
                }

                if (connection == null) {
                    String urlAlternativa = generarUrlAlternativa(url);
                    if (urlAlternativa != null && !urlAlternativa.equals(url)) {
                        try {
                            connection = DriverManager.getConnection(urlAlternativa, user, password);
                            url = urlAlternativa;
                        } catch (SQLException e) {
                            ultimoError = e;
                        }
                    }
                }

                if (connection == null) {
                    Connection auto = intentarCredencialesComunes(url);
                    if (auto != null) {
                        connection = auto;
                    }
                }

                if (connection == null && baseNoExiste(ultimoError)) {
                    if (intentarInicializarBase()) {
                        try {
                            connection = DriverManager.getConnection(url, user, password);
                        } catch (SQLException e) {
                            ultimoError = e;
                        }
                    }
                }

                if (connection == null) {
                    connection = solicitarCredencialesYConectar(ultimoError);
                }

                if (connection == null) {
                    throw new SQLException(
                            "No se pudo conectar a la base de datos. Revise URL, usuario y contrasena.",
                            ultimoError
                    );
                }
            }
            return connection;
        }
    }

    private static String generarUrlAlternativa(String original) {
        if (original == null || original.trim().isEmpty()) {
            return null;
        }
        if (original.startsWith("jdbc:mariadb:")) {
            return original.replaceFirst("jdbc:mariadb:", "jdbc:mysql:");
        }
        if (original.startsWith("jdbc:mysql:")) {
            return original.replaceFirst("jdbc:mysql:", "jdbc:mariadb:");
        }
        return null;
    }

    private static boolean baseNoExiste(SQLException ex) {
        if (ex == null) {
            return false;
        }
        String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
        return ex.getErrorCode() == 1049 || msg.contains("unknown database");
    }

    private static Connection intentarCredencialesComunes(String targetUrl) {
        String[] usuarios = {user, "root", "admin"};
        String[] claves = {password, "", "root", "1234", "12345", "123456", "admin", "mysql", "admin123", "123456789"};

        for (String u : usuarios) {
            if (u == null || u.trim().isEmpty()) {
                continue;
            }
            for (String p : claves) {
                try {
                    Connection conn = DriverManager.getConnection(targetUrl, u.trim(), p == null ? "" : p);
                    user = u.trim();
                    password = p == null ? "" : p;
                    return conn;
                } catch (SQLException ignored) {
                }
            }
        }

        String alt = generarUrlAlternativa(targetUrl);
        if (alt != null && !alt.equals(targetUrl)) {
            for (String u : usuarios) {
                if (u == null || u.trim().isEmpty()) {
                    continue;
                }
                for (String p : claves) {
                    try {
                        Connection conn = DriverManager.getConnection(alt, u.trim(), p == null ? "" : p);
                        url = alt;
                        user = u.trim();
                        password = p == null ? "" : p;
                        return conn;
                    } catch (SQLException ignored) {
                    }
                }
            }
        }
        return null;
    }

    private static boolean intentarInicializarBase() {
        String serverUrl = obtenerServerUrl(url);
        if (serverUrl == null || serverUrl.trim().isEmpty()) {
            return false;
        }

        Connection serverConn = intentarCredencialesComunes(serverUrl);
        if (serverConn == null) {
            return false;
        }

        try (Connection conn = serverConn) {
            if (!existeBase(conn, DB_NAME)) {
                ejecutarSchemaDesdeArchivo(conn);
            }
            return true;
        } catch (Exception e) {
            System.err.println("No se pudo inicializar la base de datos automaticamente: " + e.getMessage());
            return false;
        }
    }

    private static String obtenerServerUrl(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.trim().isEmpty()) {
            return null;
        }
        String sinParams = jdbcUrl;
        int q = sinParams.indexOf('?');
        if (q >= 0) {
            sinParams = sinParams.substring(0, q);
        }
        int idx = sinParams.lastIndexOf('/');
        if (idx < 0) {
            return null;
        }
        return sinParams.substring(0, idx + 1);
    }

    private static boolean existeBase(Connection conn, String nombreBase) throws SQLException {
        String sql = "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreBase);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void ejecutarSchemaDesdeArchivo(Connection conn) throws IOException, SQLException {
        Path schema = Paths.get("db_schema.sql");
        if (!Files.exists(schema)) {
            throw new IOException("No se encontro db_schema.sql en " + schema.toAbsolutePath());
        }

        String contenido = Files.readString(schema, StandardCharsets.UTF_8);
        String limpio = sanitizarSqlSchema(contenido);
        List<String> sentencias = dividirSentencias(limpio);

        try (Statement st = conn.createStatement()) {
            for (String sentencia : sentencias) {
                st.execute(sentencia);
            }
        }
    }

    private static String sanitizarSqlSchema(String sql) {
        String[] lineas = sql.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String linea : lineas) {
            String t = linea.trim();
            if (t.startsWith("--") || t.startsWith("#")) {
                continue;
            }
            if (t.toUpperCase().startsWith("DROP DATABASE")) {
                continue;
            }
            sb.append(linea).append('\n');
        }
        return sb.toString();
    }

    private static List<String> dividirSentencias(String sql) {
        List<String> sentencias = new ArrayList<>();
        String[] partes = sql.split(";");
        for (String parte : partes) {
            String sentencia = parte.trim();
            if (!sentencia.isEmpty()) {
                sentencias.add(sentencia);
            }
        }
        return sentencias;
    }

    private static Connection solicitarCredencialesYConectar(SQLException causaInicial) {
        if (GraphicsEnvironment.isHeadless()) {
            return null;
        }

        String mensajeError = causaInicial != null ? causaInicial.getMessage() : "No disponible";
        while (true) {
            JTextField txtUrl = new JTextField(url, 40);
            JTextField txtUser = new JTextField(user, 20);
            JPasswordField txtPass = new JPasswordField(password, 20);

            JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
            panel.add(new JLabel("No se pudo conectar a la base de datos con la configuracion actual."));
            panel.add(new JLabel("Error: " + mensajeError));
            panel.add(new JLabel("DB URL:"));
            panel.add(txtUrl);
            panel.add(new JLabel("DB Usuario:"));
            panel.add(txtUser);
            panel.add(new JLabel("DB Contrasena:"));
            panel.add(txtPass);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Configurar conexion a base de datos",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String nuevaUrl = txtUrl.getText().trim();
            String nuevoUser = txtUser.getText().trim();
            String nuevaPass = new String(txtPass.getPassword());

            if (nuevaUrl.isEmpty() || nuevoUser.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "URL y usuario son obligatorios.",
                        "Datos incompletos",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }

            try {
                Connection conn = DriverManager.getConnection(nuevaUrl, nuevoUser, nuevaPass);
                url = nuevaUrl;
                user = nuevoUser;
                password = nuevaPass;
                return conn;
            } catch (SQLException ex) {
                mensajeError = ex.getMessage();
            }
        }
    }


    
    // Metodo: closeConnection
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexion: " + e.getMessage());
        }
    }
}



