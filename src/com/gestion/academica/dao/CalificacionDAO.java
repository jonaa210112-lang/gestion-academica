package com.gestion.academica.dao;

import com.gestion.academica.modelo.Calificacion;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase CalificacionDAO

public class CalificacionDAO {

    
    // Metodo: guardar
    public boolean guardar(Calificacion calificacion) {
        String sql = "INSERT INTO calificaciones (id_matricula, id_estudiante, nombre_estudiante, " +
                    "id_curso, nombre_curso, parcial1, parcial2, parcial3, trabajos, participacion, " +
                    "examen_final, nota_final, estado) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, calificacion.getIdMatricula());
            pstmt.setInt(2, calificacion.getIdEstudiante());
            pstmt.setString(3, calificacion.getNombreEstudiante());
            pstmt.setInt(4, calificacion.getIdCurso());
            pstmt.setString(5, calificacion.getNombreCurso());
            pstmt.setDouble(6, calificacion.getParcial1());
            pstmt.setDouble(7, calificacion.getParcial2());
            pstmt.setDouble(8, calificacion.getParcial3());
            pstmt.setDouble(9, calificacion.getTrabajos());
            pstmt.setDouble(10, calificacion.getParticipacion());
            pstmt.setDouble(11, calificacion.getExamenFinal());
            pstmt.setDouble(12, calificacion.getNotaFinal());
            pstmt.setString(13, calificacion.getEstado());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al guardar calificacion: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Calificacion buscarPorId(int id) {
        String sql = "SELECT * FROM calificaciones WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar calificacion: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerTodas
    public List<Calificacion> obtenerTodas() {
        List<Calificacion> calificaciones = new ArrayList<>();
        String sql = "SELECT * FROM calificaciones ORDER BY nombre_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                calificaciones.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener calificaciones: " + e.getMessage());
        }
        return calificaciones;
    }

    
    // Metodo: obtenerPorEstudiante
    public List<Calificacion> obtenerPorEstudiante(int idEstudiante) {
        List<Calificacion> calificaciones = new ArrayList<>();
        String sql = "SELECT * FROM calificaciones WHERE id_estudiante = ? ORDER BY nombre_curso";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEstudiante);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                calificaciones.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por estudiante: " + e.getMessage());
        }
        return calificaciones;
    }

    
    // Metodo: obtenerPorCurso
    public List<Calificacion> obtenerPorCurso(int idCurso) {
        List<Calificacion> calificaciones = new ArrayList<>();
        String sql = "SELECT * FROM calificaciones WHERE id_curso = ? ORDER BY nombre_estudiante";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCurso);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                calificaciones.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por curso: " + e.getMessage());
        }
        return calificaciones;
    }

    
    // Metodo: obtenerPorMatricula
    public Calificacion obtenerPorMatricula(int idMatricula) {
        String sql = "SELECT * FROM calificaciones WHERE id_matricula = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idMatricula);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener por matricula: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: obtenerAprobados
    public List<Calificacion> obtenerAprobados(int idCurso) {
        List<Calificacion> calificaciones = new ArrayList<>();
        String sql = "SELECT * FROM calificaciones WHERE id_curso = ? AND nota_final >= 6.0 ORDER BY nota_final DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCurso);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                calificaciones.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener aprobados: " + e.getMessage());
        }
        return calificaciones;
    }

    
    // Metodo: obtenerReprobados
    public List<Calificacion> obtenerReprobados(int idCurso) {
        List<Calificacion> calificaciones = new ArrayList<>();
        String sql = "SELECT * FROM calificaciones WHERE id_curso = ? AND nota_final < 6.0 ORDER BY nota_final ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCurso);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                calificaciones.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener reprobados: " + e.getMessage());
        }
        return calificaciones;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Calificacion calificacion) {
        String sql = "UPDATE calificaciones SET id_matricula = ?, id_estudiante = ?, nombre_estudiante = ?, " +
                    "id_curso = ?, nombre_curso = ?, parcial1 = ?, parcial2 = ?, parcial3 = ?, " +
                    "trabajos = ?, participacion = ?, examen_final = ?, nota_final = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, calificacion.getIdMatricula());
            pstmt.setInt(2, calificacion.getIdEstudiante());
            pstmt.setString(3, calificacion.getNombreEstudiante());
            pstmt.setInt(4, calificacion.getIdCurso());
            pstmt.setString(5, calificacion.getNombreCurso());
            pstmt.setDouble(6, calificacion.getParcial1());
            pstmt.setDouble(7, calificacion.getParcial2());
            pstmt.setDouble(8, calificacion.getParcial3());
            pstmt.setDouble(9, calificacion.getTrabajos());
            pstmt.setDouble(10, calificacion.getParticipacion());
            pstmt.setDouble(11, calificacion.getExamenFinal());
            pstmt.setDouble(12, calificacion.getNotaFinal());
            pstmt.setString(13, calificacion.getEstado());
            pstmt.setInt(14, calificacion.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar calificacion: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        String sql = "DELETE FROM calificaciones WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar calificacion: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: calcularPromedioGrupo
    public double calcularPromedioGrupo(int idCurso) {
        String sql = "SELECT AVG(nota_final) as promedio FROM calificaciones WHERE id_curso = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCurso);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double promedio = rs.getDouble("promedio");
                return promedio > 0 ? Math.round(promedio * 100.0) / 100.0 : 0.0;
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular promedio: " + e.getMessage());
        }
        return 0.0;
    }

    
    private Calificacion mapearResultado(ResultSet rs) throws SQLException {
        Calificacion calificacion = new Calificacion();
        calificacion.setId(rs.getInt("id"));
        calificacion.setIdMatricula(rs.getInt("id_matricula"));
        calificacion.setIdEstudiante(rs.getInt("id_estudiante"));
        calificacion.setNombreEstudiante(rs.getString("nombre_estudiante"));
        calificacion.setIdCurso(rs.getInt("id_curso"));
        calificacion.setNombreCurso(rs.getString("nombre_curso"));
        calificacion.setParcial1(rs.getDouble("parcial1"));
        calificacion.setParcial2(rs.getDouble("parcial2"));
        calificacion.setParcial3(rs.getDouble("parcial3"));
        calificacion.setTrabajos(rs.getDouble("trabajos"));
        calificacion.setParticipacion(rs.getDouble("participacion"));
        calificacion.setExamenFinal(rs.getDouble("examen_final"));
        calificacion.setNotaFinal(rs.getDouble("nota_final"));
        calificacion.setEstado(rs.getString("estado"));
        return calificacion;
    }
}



