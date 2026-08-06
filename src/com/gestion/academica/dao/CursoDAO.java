package com.gestion.academica.dao;

import com.gestion.academica.modelo.Curso;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase CursoDAO

public class CursoDAO {

    
    // Metodo: guardar
    public boolean guardar(Curso curso) {
        String sql = "INSERT INTO cursos (codigo, nombre, descripcion, creditos, horas, id_profesor, " +
                    "nombre_profesor, capacidad, estudiantes_matriculados, estado) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, curso.getCodigo());
            pstmt.setString(2, curso.getNombre());
            pstmt.setString(3, curso.getDescripcion());
            pstmt.setInt(4, curso.getCreditos());
            pstmt.setInt(5, curso.getHoras());
            pstmt.setInt(6, curso.getIdProfesor());
            pstmt.setString(7, curso.getNombreProfesor());
            pstmt.setInt(8, curso.getCapacidad());
            pstmt.setInt(9, curso.getEstudiantesMatriculados());
            pstmt.setString(10, curso.getEstado());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al guardar curso: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Curso buscarPorId(int id) {
        String sql = "SELECT * FROM cursos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar curso: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorCodigo
    public Curso buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM cursos WHERE codigo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar por codigo: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerTodos
    public List<Curso> obtenerTodos() {
        List<Curso> cursos = new ArrayList<>();
        String sql = "SELECT * FROM cursos ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                cursos.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cursos: " + e.getMessage());
        }
        return cursos;
    }

    
    // Metodo: obtenerPorProfesor
    public List<Curso> obtenerPorProfesor(int idProfesor) {
        List<Curso> cursos = new ArrayList<>();
        String sql = "SELECT * FROM cursos WHERE id_profesor = ? ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idProfesor);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                cursos.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por profesor: " + e.getMessage());
        }
        return cursos;
    }

    // Metodo: obtenerPorNombreProfesor
    public List<Curso> obtenerPorNombreProfesor(String nombreProfesor) {
        List<Curso> cursos = new ArrayList<>();
        String sql = "SELECT * FROM cursos WHERE nombre_profesor = ? ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombreProfesor);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                cursos.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cursos por nombre de profesor: " + e.getMessage());
        }
        return cursos;
    }

    
    // Metodo: obtenerDisponibles
    public List<Curso> obtenerDisponibles() {
        List<Curso> cursos = new ArrayList<>();
        String sql = "SELECT * FROM cursos WHERE estudiantes_matriculados < capacidad AND estado = 'ACTIVO'";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                cursos.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cursos disponibles: " + e.getMessage());
        }
        return cursos;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Curso curso) {
        String sql = "UPDATE cursos SET codigo = ?, nombre = ?, descripcion = ?, creditos = ?, " +
                    "horas = ?, id_profesor = ?, nombre_profesor = ?, capacidad = ?, " +
                    "estudiantes_matriculados = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, curso.getCodigo());
            pstmt.setString(2, curso.getNombre());
            pstmt.setString(3, curso.getDescripcion());
            pstmt.setInt(4, curso.getCreditos());
            pstmt.setInt(5, curso.getHoras());
            pstmt.setInt(6, curso.getIdProfesor());
            pstmt.setString(7, curso.getNombreProfesor());
            pstmt.setInt(8, curso.getCapacidad());
            pstmt.setInt(9, curso.getEstudiantesMatriculados());
            pstmt.setString(10, curso.getEstado());
            pstmt.setInt(11, curso.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar curso: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        String sql = "DELETE FROM cursos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar curso: " + e.getMessage());
            return false;
        }
    }

    
    private Curso mapearResultado(ResultSet rs) throws SQLException {
        Curso curso = new Curso();
        curso.setId(rs.getInt("id"));
        curso.setCodigo(rs.getString("codigo"));
        curso.setNombre(rs.getString("nombre"));
        curso.setDescripcion(rs.getString("descripcion"));
        curso.setCreditos(rs.getInt("creditos"));
        curso.setHoras(rs.getInt("horas"));
        curso.setIdProfesor(rs.getInt("id_profesor"));
        curso.setNombreProfesor(rs.getString("nombre_profesor"));
        curso.setCapacidad(rs.getInt("capacidad"));
        curso.setEstudiantesMatriculados(rs.getInt("estudiantes_matriculados"));
        curso.setEstado(rs.getString("estado"));
        return curso;
    }
}



