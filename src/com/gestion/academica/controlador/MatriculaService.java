package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Matricula;
import com.gestion.academica.dao.MatriculaDAO;

import java.util.List;


// Clase MatriculaService

public class MatriculaService {
    private MatriculaDAO matriculaDAO = new MatriculaDAO();

    
    // Metodo: registrarMatricula
    public boolean registrarMatricula(Matricula matricula) {
        if (matricula.getIdEstudiante() <= 0) {
            System.err.println("ID de estudiante invalido");
            return false;
        }

        if (matricula.getIdCurso() <= 0) {
            System.err.println("ID de curso invalido");
            return false;
        }
        if (matriculaDAO.existeMatricula(matricula.getIdEstudiante(), matricula.getIdCurso())) {
            System.err.println("El estudiante ya esta matriculado en este curso");
            return false;
        }

        return matriculaDAO.guardar(matricula);
    }

    
    // Metodo: obtenerMatricula
    public Matricula obtenerMatricula(int id) {
        return matriculaDAO.buscarPorId(id);
    }

    
    // Metodo: obtenerTodas
    public List<Matricula> obtenerTodas() {
        return matriculaDAO.obtenerTodas();
    }

    
    // Metodo: obtenerPorEstudiante
    public List<Matricula> obtenerPorEstudiante(int idEstudiante) {
        return matriculaDAO.obtenerPorEstudiante(idEstudiante);
    }

    
    // Metodo: obtenerPorCurso
    public List<Matricula> obtenerPorCurso(int idCurso) {
        return matriculaDAO.obtenerPorCurso(idCurso);
    }

    
    // Metodo: obtenerActivas
    public List<Matricula> obtenerActivas() {
        return matriculaDAO.obtenerActivas();
    }

    
    // Metodo: obtenerCompletadas
    public List<Matricula> obtenerCompletadas() {
        return matriculaDAO.obtenerCompletadas();
    }

    
    // Metodo: actualizarMatricula
    public boolean actualizarMatricula(Matricula matricula) {
        if (matricula == null || matricula.getId() <= 0) {
            return false;
        }
        return matriculaDAO.actualizar(matricula);
    }

    
    // Metodo: retirarEstudiante
    public boolean retirarEstudiante(int idMatricula) {
        Matricula matricula = matriculaDAO.buscarPorId(idMatricula);
        if (matricula != null) {
            matricula.retirar();
            return matriculaDAO.actualizar(matricula);
        }
        return false;
    }

    
    // Metodo: completarMatricula
    public boolean completarMatricula(int idMatricula) {
        Matricula matricula = matriculaDAO.buscarPorId(idMatricula);
        if (matricula != null) {
            matricula.setEstado("COMPLETADA");
            return matriculaDAO.actualizar(matricula);
        }
        return false;
    }

    
    // Metodo: actualizarNotaFinal
    public boolean actualizarNotaFinal(int idMatricula, double notaFinal) {
        if (notaFinal < 0.0 || notaFinal > 10.0) {
            System.err.println("La nota debe estar entre 0.0 y 10.0");
            return false;
        }

        Matricula matricula = matriculaDAO.buscarPorId(idMatricula);
        if (matricula != null) {
            matricula.setNotaFinal(notaFinal);
            return matriculaDAO.actualizar(matricula);
        }
        return false;
    }

    
    // Metodo: eliminarMatricula
    public boolean eliminarMatricula(int id) {
        if (id <= 0) {
            return false;
        }
        return matriculaDAO.eliminar(id);
    }

    
    // Metodo: obtenerTotalMatriculasActivas
    public int obtenerTotalMatriculasActivas() {
        return matriculaDAO.obtenerActivas().size();
    }

    
    // Metodo: obtenerTotalEstudiantesPorCurso
    public int obtenerTotalEstudiantesPorCurso(int idCurso) {
        return matriculaDAO.obtenerPorCurso(idCurso).size();
    }

    
    // Metodo: obtenerPromedioNotas
    public double obtenerPromedioNotas(int idCurso) {
        List<Matricula> matriculas = matriculaDAO.obtenerPorCurso(idCurso);
        if (matriculas.isEmpty()) {
            return 0.0;
        }
        double suma = matriculas.stream().mapToDouble(Matricula::getNotaFinal).sum();
        return Math.round((suma / matriculas.size()) * 100.0) / 100.0;
    }
}



