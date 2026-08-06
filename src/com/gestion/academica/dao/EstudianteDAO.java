package com.gestion.academica.dao;

import com.gestion.academica.modelo.Estudiante;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase EstudianteDAO

public class EstudianteDAO {
    private String ultimoError;

    // Metodo: getUltimoError
    public String getUltimoError() {
        return ultimoError;
    }

    
    // Metodo: guardar
    public boolean guardar(Estudiante estudiante) {
        ultimoError = null;
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (tieneColumnaEnTabla(conn, "estudiantes", "matricula")) {
                String sql = "INSERT INTO estudiantes (cedula, nombre, apellido, email, telefono, direccion, " +
                        "usuario, contrasena, matricula, carrera, semestre, promedio, fecha_ingreso, activo) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, estudiante.getCedula());
                    pstmt.setString(2, estudiante.getNombre());
                    pstmt.setString(3, estudiante.getApellido());
                    pstmt.setString(4, estudiante.getEmail());
                    pstmt.setString(5, estudiante.getTelefono());
                    pstmt.setString(6, estudiante.getDireccion());
                    pstmt.setString(7, estudiante.getUsuario());
                    pstmt.setString(8, estudiante.getContrasena());
                    pstmt.setString(9, estudiante.getMatricula());
                    pstmt.setString(10, estudiante.getCarrera());
                    pstmt.setInt(11, estudiante.getSemestre());
                    pstmt.setDouble(12, estudiante.getPromedio());
                    pstmt.setString(13, estudiante.getFechaIngreso());
                    pstmt.setBoolean(14, estudiante.isActivo());
                    return pstmt.executeUpdate() > 0;
                }
            }
            String sql = "INSERT INTO estudiantes (cedula, nombre, apellido, correo, telefono, id_usuario) VALUES (?, ?, ?, ?, ?, NULL)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, estudiante.getCedula());
                pstmt.setString(2, estudiante.getNombre());
                pstmt.setString(3, estudiante.getApellido());
                pstmt.setString(4, estudiante.getEmail());
                pstmt.setString(5, estudiante.getTelefono());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al guardar estudiante: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Estudiante buscarPorId(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String idColumna = tieneColumnaEnTabla(conn, "estudiantes", "id") ? "id" : "id_estudiante";
            String sql = "SELECT * FROM estudiantes WHERE " + idColumna + " = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapearResultado(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar estudiante: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorMatricula
    public Estudiante buscarPorMatricula(String matricula) {
        String sql = "SELECT * FROM estudiantes WHERE matricula = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricula);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por matricula: " + e.getMessage());
        }
        return null;
    }

    // Metodo: buscarPorUsuario
    public Estudiante buscarPorUsuario(String usuario) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql;
            if (tieneColumnaEnTabla(conn, "estudiantes", "usuario")) {
                sql = "SELECT * FROM estudiantes WHERE usuario = ?";
            } else if (tieneColumnaEnTabla(conn, "estudiantes", "id_usuario") && tieneColumnaEnTabla(conn, "usuarios", "id_usuario")) {
                sql = "SELECT e.* FROM estudiantes e JOIN usuarios u ON e.id_usuario = u.id_usuario WHERE u.usuario = ?";
            } else {
                return null;
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, usuario);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return mapearResultado(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar estudiante por usuario: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerTodos
    public List<Estudiante> obtenerTodos() {
        List<Estudiante> estudiantes = new ArrayList<>();
        String sql = "SELECT * FROM estudiantes ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                estudiantes.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener estudiantes: " + e.getMessage());
        }
        return estudiantes;
    }

    
    // Metodo: obtenerPorCarrera
    public List<Estudiante> obtenerPorCarrera(String carrera) {
        List<Estudiante> estudiantes = new ArrayList<>();
        String sql = "SELECT * FROM estudiantes WHERE carrera = ? ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, carrera);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                estudiantes.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por carrera: " + e.getMessage());
        }
        return estudiantes;
    }

    
    // Metodo: obtenerEnRiesgo
    public List<Estudiante> obtenerEnRiesgo() {
        List<Estudiante> estudiantes = new ArrayList<>();
        String sql = "SELECT * FROM estudiantes WHERE promedio < 6.0 AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                estudiantes.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener estudiantes en riesgo: " + e.getMessage());
        }
        return estudiantes;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Estudiante estudiante) {
        ultimoError = null;
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (tieneColumnaEnTabla(conn, "estudiantes", "matricula")) {
                String sql = "UPDATE estudiantes SET cedula = ?, nombre = ?, apellido = ?, email = ?, " +
                        "telefono = ?, direccion = ?, usuario = ?, contrasena = ?, matricula = ?, " +
                        "carrera = ?, semestre = ?, promedio = ?, fecha_ingreso = ?, activo = ? WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, estudiante.getCedula());
                    pstmt.setString(2, estudiante.getNombre());
                    pstmt.setString(3, estudiante.getApellido());
                    pstmt.setString(4, estudiante.getEmail());
                    pstmt.setString(5, estudiante.getTelefono());
                    pstmt.setString(6, estudiante.getDireccion());
                    pstmt.setString(7, estudiante.getUsuario());
                    pstmt.setString(8, estudiante.getContrasena());
                    pstmt.setString(9, estudiante.getMatricula());
                    pstmt.setString(10, estudiante.getCarrera());
                    pstmt.setInt(11, estudiante.getSemestre());
                    pstmt.setDouble(12, estudiante.getPromedio());
                    pstmt.setString(13, estudiante.getFechaIngreso());
                    pstmt.setBoolean(14, estudiante.isActivo());
                    pstmt.setInt(15, estudiante.getId());
                    return pstmt.executeUpdate() > 0;
                }
            }

            String sql = "UPDATE estudiantes SET cedula = ?, nombre = ?, apellido = ?, correo = ?, telefono = ? WHERE id_estudiante = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, estudiante.getCedula());
                pstmt.setString(2, estudiante.getNombre());
                pstmt.setString(3, estudiante.getApellido());
                pstmt.setString(4, estudiante.getEmail());
                pstmt.setString(5, estudiante.getTelefono());
                pstmt.setInt(6, estudiante.getId());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al actualizar estudiante: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        ultimoError = null;
        String sql = "DELETE FROM estudiantes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al eliminar estudiante: " + e.getMessage());
            return false;
        }
    }

    
    private Estudiante mapearResultado(ResultSet rs) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setId(obtenerEnteroSeguro(rs, "id", "id_estudiante"));
        estudiante.setCedula(obtenerTextoSeguro(rs, "cedula"));
        estudiante.setNombre(obtenerTextoSeguro(rs, "nombre"));
        estudiante.setApellido(obtenerTextoSeguro(rs, "apellido"));
        estudiante.setEmail(obtenerTextoSeguro(rs, "email", "correo"));
        estudiante.setTelefono(obtenerTextoSeguro(rs, "telefono"));
        estudiante.setDireccion(obtenerTextoSeguro(rs, "direccion"));
        estudiante.setUsuario(obtenerTextoSeguro(rs, "usuario"));
        estudiante.setContrasena(obtenerTextoSeguro(rs, "contrasena"));
        estudiante.setMatricula(obtenerTextoSeguro(rs, "matricula"));
        estudiante.setCarrera(obtenerTextoSeguro(rs, "carrera"));
        estudiante.setSemestre(obtenerEnteroSeguro(rs, "semestre"));
        estudiante.setPromedio(obtenerDecimalSeguro(rs, "promedio"));
        estudiante.setFechaIngreso(obtenerTextoSeguro(rs, "fecha_ingreso"));
        estudiante.setActivo(obtenerBooleanoSeguro(rs, "activo", "estado"));
        return estudiante;
    }

    private boolean tieneColumnaEnTabla(Connection conn, String tabla, String columna) throws SQLException {
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet rs = metaData.getColumns(conn.getCatalog(), null, tabla, columna)) {
            return rs.next();
        }
    }

    // Metodo: obtenerTextoSeguro
    private String obtenerTextoSeguro(ResultSet rs, String... columnas) {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                String valor = rs.getString(columna);
                return valor != null ? valor : "";
            } catch (SQLException ignored) {
            }
        }
        return "";
    }

    // Metodo: obtenerEnteroSeguro
    private int obtenerEnteroSeguro(ResultSet rs, String... columnas) {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                return rs.getInt(columna);
            } catch (SQLException ignored) {
            }
        }
        return 0;
    }

    // Metodo: obtenerDecimalSeguro
    private double obtenerDecimalSeguro(ResultSet rs, String... columnas) {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                return rs.getDouble(columna);
            } catch (SQLException ignored) {
            }
        }
        return 0.0;
    }

    // Metodo: obtenerBooleanoSeguro
    private boolean obtenerBooleanoSeguro(ResultSet rs, String... columnas) {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                return rs.getBoolean(columna);
            } catch (SQLException ignored) {
            }
        }
        return true;
    }
}



