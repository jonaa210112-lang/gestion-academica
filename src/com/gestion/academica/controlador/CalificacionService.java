package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Calificacion;
import com.gestion.academica.dao.CalificacionDAO;

import java.util.List;


// Clase CalificacionService

public class CalificacionService {
    private CalificacionDAO calificacionDAO = new CalificacionDAO();

    
    // Metodo: registrarCalificacion
    public boolean registrarCalificacion(Calificacion calificacion) {
        if (calificacion.getIdEstudiante() <= 0) {
            System.err.println("ID de estudiante invalido");
            return false;
        }

        if (calificacion.getIdCurso() <= 0) {
            System.err.println("ID de curso invalido");
            return false;
        }

        return calificacionDAO.guardar(calificacion);
    }

    
    // Metodo: obtenerCalificacion
    public Calificacion obtenerCalificacion(int id) {
        return calificacionDAO.buscarPorId(id);
    }

    
    // Metodo: obtenerTodas
    public List<Calificacion> obtenerTodas() {
        return calificacionDAO.obtenerTodas();
    }

    
    // Metodo: obtenerPorEstudiante
    public List<Calificacion> obtenerPorEstudiante(int idEstudiante) {
        return calificacionDAO.obtenerPorEstudiante(idEstudiante);
    }

    
    // Metodo: obtenerPorCurso
    public List<Calificacion> obtenerPorCurso(int idCurso) {
        return calificacionDAO.obtenerPorCurso(idCurso);
    }

    
    // Metodo: obtenerPorMatricula
    public Calificacion obtenerPorMatricula(int idMatricula) {
        return calificacionDAO.obtenerPorMatricula(idMatricula);
    }

    
    // Metodo: obtenerAprobados
    public List<Calificacion> obtenerAprobados(int idCurso) {
        return calificacionDAO.obtenerAprobados(idCurso);
    }

    
    // Metodo: obtenerReprobados
    public List<Calificacion> obtenerReprobados(int idCurso) {
        return calificacionDAO.obtenerReprobados(idCurso);
    }

    
    // Metodo: actualizarCalificacion
    public boolean actualizarCalificacion(Calificacion calificacion) {
        if (calificacion == null || calificacion.getId() <= 0) {
            return false;
        }
        return calificacionDAO.actualizar(calificacion);
    }

    
    // Metodo: registrarParcial
    public boolean registrarParcial(int idCalificacion, int numeroParcial, double nota) {
        if (nota < 0.0 || nota > 10.0) {
            System.err.println("La nota debe estar entre 0.0 y 10.0");
            return false;
        }

        Calificacion calificacion = calificacionDAO.buscarPorId(idCalificacion);
        if (calificacion != null) {
            switch (numeroParcial) {
                case 1:
                    calificacion.setParcial1(nota);
                    break;
                case 2:
                    calificacion.setParcial2(nota);
                    break;
                case 3:
                    calificacion.setParcial3(nota);
                    break;
                default:
                    return false;
            }
            return calificacionDAO.actualizar(calificacion);
        }
        return false;
    }

    
    // Metodo: registrarTrabajos
    public boolean registrarTrabajos(int idCalificacion, double nota) {
        if (nota < 0.0 || nota > 10.0) {
            System.err.println("La nota debe estar entre 0.0 y 10.0");
            return false;
        }

        Calificacion calificacion = calificacionDAO.buscarPorId(idCalificacion);
        if (calificacion != null) {
            calificacion.setTrabajos(nota);
            return calificacionDAO.actualizar(calificacion);
        }
        return false;
    }

    
    // Metodo: registrarParticipacion
    public boolean registrarParticipacion(int idCalificacion, double nota) {
        if (nota < 0.0 || nota > 10.0) {
            System.err.println("La nota debe estar entre 0.0 y 10.0");
            return false;
        }

        Calificacion calificacion = calificacionDAO.buscarPorId(idCalificacion);
        if (calificacion != null) {
            calificacion.setParticipacion(nota);
            return calificacionDAO.actualizar(calificacion);
        }
        return false;
    }

    
    // Metodo: registrarExamenFinal
    public boolean registrarExamenFinal(int idCalificacion, double nota) {
        if (nota < 0.0 || nota > 10.0) {
            System.err.println("La nota debe estar entre 0.0 y 10.0");
            return false;
        }

        Calificacion calificacion = calificacionDAO.buscarPorId(idCalificacion);
        if (calificacion != null) {
            calificacion.setExamenFinal(nota);
            calificacion.calcularNotaFinal();
            return calificacionDAO.actualizar(calificacion);
        }
        return false;
    }

    
    // Metodo: calcularNotaFinal
    public double calcularNotaFinal(int idCalificacion) {
        Calificacion calificacion = calificacionDAO.buscarPorId(idCalificacion);
        if (calificacion != null) {
            return calificacion.calcularNotaFinal();
        }
        return 0.0;
    }

    
    // Metodo: eliminarCalificacion
    public boolean eliminarCalificacion(int id) {
        if (id <= 0) {
            return false;
        }
        return calificacionDAO.eliminar(id);
    }

    
    // Metodo: obtenerPromedioGrupo
    public double obtenerPromedioGrupo(int idCurso) {
        return calificacionDAO.calcularPromedioGrupo(idCurso);
    }

    
    // Metodo: obtenerTotalAprobados
    public int obtenerTotalAprobados(int idCurso) {
        return calificacionDAO.obtenerAprobados(idCurso).size();
    }

    
    // Metodo: obtenerTotalReprobados
    public int obtenerTotalReprobados(int idCurso) {
        return calificacionDAO.obtenerReprobados(idCurso).size();
    }

    
    // Metodo: obtenerTasaAprobacion
    public double obtenerTasaAprobacion(int idCurso) {
        List<Calificacion> todas = calificacionDAO.obtenerPorCurso(idCurso);
        if (todas.isEmpty()) {
            return 0.0;
        }
        int aprobados = (int) todas.stream().filter(Calificacion::aprobo).count();
        return Math.round(((double) aprobados / todas.size()) * 100.0 * 100.0) / 100.0;
    }
}



