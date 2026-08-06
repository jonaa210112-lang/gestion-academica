package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Estudiante;
import com.gestion.academica.dao.EstudianteDAO;

import java.util.List;


// Clase EstudianteService

public class EstudianteService {
    private EstudianteDAO estudianteDAO = new EstudianteDAO();

    // Metodo: getUltimoError
    public String getUltimoError() {
        return estudianteDAO.getUltimoError();
    }

    
    // Metodo: registrarEstudiante
    public boolean registrarEstudiante(Estudiante estudiante) {
        if (estudiante.getNombre() == null || estudiante.getNombre().isEmpty()) {
            System.err.println("El nombre del estudiante no puede estar vacio");
            return false;
        }

        if (estudiante.getMatricula() == null || estudiante.getMatricula().isEmpty()) {
            System.err.println("La matricula no puede estar vacia");
            return false;
        }

        return estudianteDAO.guardar(estudiante);
    }

    
    // Metodo: obtenerEstudiante
    public Estudiante obtenerEstudiante(int id) {
        return estudianteDAO.buscarPorId(id);
    }

    
    // Metodo: buscarPorMatricula
    public Estudiante buscarPorMatricula(String matricula) {
        return estudianteDAO.buscarPorMatricula(matricula);
    }

    // Metodo: buscarPorUsuario
    public Estudiante buscarPorUsuario(String usuario) {
        return estudianteDAO.buscarPorUsuario(usuario);
    }

    
    // Metodo: obtenerTodos
    public List<Estudiante> obtenerTodos() {
        return estudianteDAO.obtenerTodos();
    }

    
    // Metodo: obtenerPorCarrera
    public List<Estudiante> obtenerPorCarrera(String carrera) {
        return estudianteDAO.obtenerPorCarrera(carrera);
    }

    
    // Metodo: obtenerEnRiesgo
    public List<Estudiante> obtenerEnRiesgo() {
        return estudianteDAO.obtenerEnRiesgo();
    }

    
    // Metodo: actualizarEstudiante
    public boolean actualizarEstudiante(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() <= 0) {
            return false;
        }
        return estudianteDAO.actualizar(estudiante);
    }

    
    // Metodo: actualizarPromedio
    public boolean actualizarPromedio(int idEstudiante, double nuevoPromedio) {
        Estudiante estudiante = estudianteDAO.buscarPorId(idEstudiante);
        if (estudiante != null) {
            estudiante.setPromedio(nuevoPromedio);
            return estudianteDAO.actualizar(estudiante);
        }
        return false;
    }

    
    // Metodo: eliminarEstudiante
    public boolean eliminarEstudiante(int id) {
        if (id <= 0) {
            return false;
        }
        return estudianteDAO.eliminar(id);
    }

    
    // Metodo: obtenerTotalEstudiantesActivos
    public int obtenerTotalEstudiantesActivos() {
        List<Estudiante> todos = estudianteDAO.obtenerTodos();
        return (int) todos.stream().filter(Estudiante::isActivo).count();
    }

    
    // Metodo: obtenerTotalEnRiesgo
    public int obtenerTotalEnRiesgo() {
        return estudianteDAO.obtenerEnRiesgo().size();
    }
}



