package com.gestion.academica.dao;

import com.gestion.academica.modelo.Matricula;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase MatriculaDAO

public class MatriculaDAO {

    
    // Metodo: guardar
    public boolean guardar(Matricula matricula) {
        String sql = "INSERT INTO matriculas (id_estudiante, nombre_estudiante, id_curso, nombre_curso, " +
                    "fecha_matricula, estado, nota_final) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, matricula.getIdEstudiante());
            pstmt.setString(2, matricula.getNombreEstudiante());
            pstmt.setInt(3, matricula.getIdCurso());
            pstmt.setString(4, matricula.getNombreCurso());
            pstmt.setString(5, matricula.getFechaMatricula());
            pstmt.setString(6, matricula.getEstado());
            pstmt.setDouble(7, matricula.getNotaFinal());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al guardar matricula: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Matricula buscarPorId(int id) {
        String sql = "SELECT * FROM matriculas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar matricula: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerTodas
    public List<Matricula> obtenerTodas() {
        List<Matricula> matriculas = new ArrayList<>();
        String sql = "SELECT * FROM matriculas ORDER BY fecha_matricula DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                matriculas.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener matriculas: " + e.getMessage());
        }
        return matriculas;
    }

    
    // Metodo: obtenerPorEstudiante
    public List<Matricula> obtenerPorEstudiante(int idEstudiante) {
        List<Matricula> matriculas = new ArrayList<>();
        String sql = "SELECT * FROM matriculas WHERE id_estudiante = ? ORDER BY fecha_matricula DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEstudiante);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                matriculas.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por estudiante: " + e.getMessage());
        }
        return matriculas;
    }

    
    // Metodo: obtenerPorCurso
    public List<Matricula> obtenerPorCurso(int idCurso) {
        List<Matricula> matriculas = new ArrayList<>();
        String sql = "SELECT * FROM matriculas WHERE id_curso = ? ORDER BY nombre_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCurso);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                matriculas.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por curso: " + e.getMessage());
        }
        return matriculas;
    }

    
    // Metodo: obtenerActivas
    public List<Matricula> obtenerActivas() {
        List<Matricula> matriculas = new ArrayList<>();
        String sql = "SELECT * FROM matriculas WHERE estado = 'ACTIVA' ORDER BY nombre_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                matriculas.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener matriculas activas: " + e.getMessage());
        }
        return matriculas;
    }

    
    // Metodo: obtenerCompletadas
    public List<Matricula> obtenerCompletadas() {
        List<Matricula> matriculas = new ArrayList<>();
        String sql = "SELECT * FROM matriculas WHERE estado = 'COMPLETADA' ORDER BY nombre_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                matriculas.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener matriculas completadas: " + e.getMessage());
        }
        return matriculas;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Matricula matricula) {
        String sql = "UPDATE matriculas SET id_estudiante = ?, nombre_estudiante = ?, id_curso = ?, " +
                    "nombre_curso = ?, fecha_matricula = ?, estado = ?, nota_final = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, matricula.getIdEstudiante());
            pstmt.setString(2, matricula.getNombreEstudiante());
            pstmt.setInt(3, matricula.getIdCurso());
            pstmt.setString(4, matricula.getNombreCurso());
            pstmt.setString(5, matricula.getFechaMatricula());
            pstmt.setString(6, matricula.getEstado());
            pstmt.setDouble(7, matricula.getNotaFinal());
            pstmt.setInt(8, matricula.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar matricula: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        String sql = "DELETE FROM matriculas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar matricula: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: existeMatricula
    public boolean existeMatricula(int idEstudiante, int idCurso) {
        String sql = "SELECT COUNT(*) FROM matriculas WHERE id_estudiante = ? AND id_curso = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEstudiante);
            pstmt.setInt(2, idCurso);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar matricula: " + e.getMessage());
        }
        return false;
    }

    
    private Matricula mapearResultado(ResultSet rs) throws SQLException {
        Matricula matricula = new Matricula();
        matricula.setId(rs.getInt("id"));
        matricula.setIdEstudiante(rs.getInt("id_estudiante"));
        matricula.setNombreEstudiante(rs.getString("nombre_estudiante"));
        matricula.setIdCurso(rs.getInt("id_curso"));
        matricula.setNombreCurso(rs.getString("nombre_curso"));
        matricula.setFechaMatricula(rs.getString("fecha_matricula"));
        matricula.setEstado(rs.getString("estado"));
        matricula.setNotaFinal(rs.getDouble("nota_final"));
        return matricula;
    }
}



