package com.gestion.academica.dao;

import com.gestion.academica.modelo.Profesor;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase ProfesorDAO

public class ProfesorDAO {
    private String ultimoError = "";

    
    // Metodo: guardar
    public boolean guardar(Profesor profesor) {
        ultimoError = "";
        String sql = "INSERT INTO profesores (cedula, nombre, apellido, email, telefono, direccion, " +
                    "usuario, contrasena, numero_empleado, departamento, especialidad, titulo, salario, hora_consulta, activo) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, profesor.getCedula());
            pstmt.setString(2, profesor.getNombre());
            pstmt.setString(3, profesor.getApellido());
            pstmt.setString(4, profesor.getEmail());
            pstmt.setString(5, profesor.getTelefono());
            pstmt.setString(6, profesor.getDireccion());
            pstmt.setString(7, profesor.getUsuario());
            pstmt.setString(8, profesor.getContrasena());
            pstmt.setString(9, profesor.getNumeroEmpleado());
            pstmt.setString(10, profesor.getDepartamento());
            pstmt.setString(11, profesor.getEspecialidad());
            pstmt.setString(12, profesor.getTitulo());
            pstmt.setDouble(13, profesor.getSalario());
            pstmt.setString(14, profesor.getHoraConsulta());
            pstmt.setBoolean(15, profesor.isActivo());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al guardar profesor: " + ultimoError);
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Profesor buscarPorId(int id) {
        String sql = "SELECT * FROM profesores WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar profesor: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorNumeroEmpleado
    public Profesor buscarPorNumeroEmpleado(String numeroEmpleado) {
        String sql = "SELECT * FROM profesores WHERE numero_empleado = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, numeroEmpleado);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por numero de empleado: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorCedula
    public Profesor buscarPorCedula(String cedula) {
        String sql = "SELECT * FROM profesores WHERE cedula = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cedula);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar profesor por cedula: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorUsuario
    public Profesor buscarPorUsuario(String usuario) {
        String sql = "SELECT * FROM profesores WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar profesor por usuario: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerTodos
    public List<Profesor> obtenerTodos() {
        List<Profesor> profesores = new ArrayList<>();
        String sql = "SELECT * FROM profesores ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                profesores.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener profesores: " + e.getMessage());
        }
        return profesores;
    }

    
    // Metodo: obtenerPorDepartamento
    public List<Profesor> obtenerPorDepartamento(String departamento) {
        List<Profesor> profesores = new ArrayList<>();
        String sql = "SELECT * FROM profesores WHERE departamento = ? ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, departamento);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                profesores.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por departamento: " + e.getMessage());
        }
        return profesores;
    }

    
    // Metodo: obtenerConHoraConsulta
    public List<Profesor> obtenerConHoraConsulta() {
        List<Profesor> profesores = new ArrayList<>();
        String sql = "SELECT * FROM profesores WHERE hora_consulta IS NOT NULL AND hora_consulta != '' AND activo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                profesores.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener profesores con hora de consulta: " + e.getMessage());
        }
        return profesores;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Profesor profesor) {
        ultimoError = "";
        String sql = "UPDATE profesores SET cedula = ?, nombre = ?, apellido = ?, email = ?, " +
                    "telefono = ?, direccion = ?, usuario = ?, contrasena = ?, numero_empleado = ?, " +
                    "departamento = ?, especialidad = ?, titulo = ?, salario = ?, hora_consulta = ?, activo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, profesor.getCedula());
            pstmt.setString(2, profesor.getNombre());
            pstmt.setString(3, profesor.getApellido());
            pstmt.setString(4, profesor.getEmail());
            pstmt.setString(5, profesor.getTelefono());
            pstmt.setString(6, profesor.getDireccion());
            pstmt.setString(7, profesor.getUsuario());
            pstmt.setString(8, profesor.getContrasena());
            pstmt.setString(9, profesor.getNumeroEmpleado());
            pstmt.setString(10, profesor.getDepartamento());
            pstmt.setString(11, profesor.getEspecialidad());
            pstmt.setString(12, profesor.getTitulo());
            pstmt.setDouble(13, profesor.getSalario());
            pstmt.setString(14, profesor.getHoraConsulta());
            pstmt.setBoolean(15, profesor.isActivo());
            pstmt.setInt(16, profesor.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al actualizar profesor: " + ultimoError);
            return false;
        }
    }

    // Metodo: getUltimoError
    public String getUltimoError() {
        return ultimoError;
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        String sql = "DELETE FROM profesores WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar profesor: " + e.getMessage());
            return false;
        }
    }

    
    private Profesor mapearResultado(ResultSet rs) throws SQLException {
        Profesor profesor = new Profesor();
        profesor.setId(rs.getInt("id"));
        profesor.setCedula(rs.getString("cedula"));
        profesor.setNombre(rs.getString("nombre"));
        profesor.setApellido(rs.getString("apellido"));
        profesor.setEmail(rs.getString("email"));
        profesor.setTelefono(rs.getString("telefono"));
        profesor.setDireccion(rs.getString("direccion"));
        profesor.setUsuario(rs.getString("usuario"));
        profesor.setContrasena(rs.getString("contrasena"));
        profesor.setNumeroEmpleado(rs.getString("numero_empleado"));
        profesor.setDepartamento(rs.getString("departamento"));
        profesor.setEspecialidad(rs.getString("especialidad"));
        profesor.setTitulo(rs.getString("titulo"));
        profesor.setSalario(rs.getDouble("salario"));
        profesor.setHoraConsulta(rs.getString("hora_consulta"));
        profesor.setActivo(rs.getBoolean("activo"));
        return profesor;
    }
}



