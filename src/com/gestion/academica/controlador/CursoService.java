package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Curso;
import com.gestion.academica.dao.CursoDAO;

import java.util.List;


// Clase CursoService

public class CursoService {
    private CursoDAO cursoDAO = new CursoDAO();

    
    // Metodo: registrarCurso
    public boolean registrarCurso(Curso curso) {
        if (curso.getNombre() == null || curso.getNombre().isEmpty()) {
            System.err.println("El nombre del curso no puede estar vacio");
            return false;
        }

        if (curso.getCodigo() == null || curso.getCodigo().isEmpty()) {
            System.err.println("El codigo del curso no puede estar vacio");
            return false;
        }

        if (curso.getCapacidad() <= 0) {
            System.err.println("La capacidad debe ser mayor a cero");
            return false;
        }

        return cursoDAO.guardar(curso);
    }

    
    // Metodo: obtenerCurso
    public Curso obtenerCurso(int id) {
        return cursoDAO.buscarPorId(id);
    }

    
    // Metodo: buscarPorCodigo
    public Curso buscarPorCodigo(String codigo) {
        return cursoDAO.buscarPorCodigo(codigo);
    }

    
    // Metodo: obtenerTodos
    public List<Curso> obtenerTodos() {
        return cursoDAO.obtenerTodos();
    }

    
    // Metodo: obtenerPorProfesor
    public List<Curso> obtenerPorProfesor(int idProfesor) {
        return cursoDAO.obtenerPorProfesor(idProfesor);
    }

    // Metodo: obtenerPorNombreProfesor
    public List<Curso> obtenerPorNombreProfesor(String nombreProfesor) {
        return cursoDAO.obtenerPorNombreProfesor(nombreProfesor);
    }

    
    // Metodo: obtenerDisponibles
    public List<Curso> obtenerDisponibles() {
        return cursoDAO.obtenerDisponibles();
    }

    
    // Metodo: actualizarCurso
    public boolean actualizarCurso(Curso curso) {
        if (curso == null || curso.getId() <= 0) {
            return false;
        }
        return cursoDAO.actualizar(curso);
    }

    
    // Metodo: incrementarMatriculas
    public boolean incrementarMatriculas(int idCurso) {
        Curso curso = cursoDAO.buscarPorId(idCurso);
        if (curso != null && curso.hayCapacidad()) {
            curso.setEstudiantesMatriculados(curso.getEstudiantesMatriculados() + 1);
            return cursoDAO.actualizar(curso);
        }
        return false;
    }

    
    // Metodo: decrementarMatriculas
    public boolean decrementarMatriculas(int idCurso) {
        Curso curso = cursoDAO.buscarPorId(idCurso);
        if (curso != null && curso.getEstudiantesMatriculados() > 0) {
            curso.setEstudiantesMatriculados(curso.getEstudiantesMatriculados() - 1);
            return cursoDAO.actualizar(curso);
        }
        return false;
    }

    
    // Metodo: tieneCupos
    public boolean tieneCupos(int idCurso) {
        Curso curso = cursoDAO.buscarPorId(idCurso);
        return curso != null && curso.hayCapacidad();
    }

    
    // Metodo: obtenerCuposDisponibles
    public int obtenerCuposDisponibles(int idCurso) {
        Curso curso = cursoDAO.buscarPorId(idCurso);
        if (curso != null) {
            return curso.getCuposDisponibles();
        }
        return 0;
    }

    
    // Metodo: eliminarCurso
    public boolean eliminarCurso(int id) {
        if (id <= 0) {
            return false;
        }
        return cursoDAO.eliminar(id);
    }

    
    // Metodo: obtenerTotalCursosActivos
    public int obtenerTotalCursosActivos() {
        List<Curso> todos = cursoDAO.obtenerTodos();
        return (int) todos.stream().filter(c -> c.getEstado().equals("ACTIVO")).count();
    }

    
    // Metodo: obtenerTasaOcupacionPromedio
    public double obtenerTasaOcupacionPromedio() {
        List<Curso> todos = cursoDAO.obtenerTodos();
        if (todos.isEmpty()) {
            return 0.0;
        }
        double sumaPorcentajes = todos.stream()
                .mapToDouble(Curso::getPorcentajeOcupacion)
                .sum();
        return Math.round((sumaPorcentajes / todos.size()) * 100.0) / 100.0;
    }
}



