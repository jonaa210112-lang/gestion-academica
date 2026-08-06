package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Profesor;
import com.gestion.academica.dao.ProfesorDAO;

import java.util.List;


// Clase ProfesorService

public class ProfesorService {
    private ProfesorDAO profesorDAO = new ProfesorDAO();
    private String ultimoError = "";

    
    // Metodo: registrarProfesor
    public boolean registrarProfesor(Profesor profesor) {
        ultimoError = "";

        if (profesor == null) {
            ultimoError = "Datos del profesor invalidos.";
            return false;
        }

        if (profesor.getNombre() == null || profesor.getNombre().isEmpty()) {
            System.err.println("El nombre del profesor no puede estar vacio");
            ultimoError = "El nombre del profesor no puede estar vacio.";
            return false;
        }

        if (profesor.getNumeroEmpleado() == null || profesor.getNumeroEmpleado().isEmpty()) {
            System.err.println("El numero de empleado no puede estar vacio");
            ultimoError = "El numero de empleado no puede estar vacio.";
            return false;
        }

        if (profesor.getSalario() <= 0) {
            System.err.println("El salario debe ser mayor a cero");
            ultimoError = "El salario debe ser mayor a cero.";
            return false;
        }

        if (profesor.getCedula() == null || profesor.getCedula().trim().isEmpty()) {
            ultimoError = "La cedula es obligatoria.";
            return false;
        }

        if (profesor.getUsuario() == null || profesor.getUsuario().trim().isEmpty()) {
            ultimoError = "El usuario es obligatorio.";
            return false;
        }

        Profesor porCedula = profesorDAO.buscarPorCedula(profesor.getCedula().trim());
        if (porCedula != null) {
            ultimoError = "La cedula ya esta registrada.";
            return false;
        }

        Profesor porNumeroEmpleado = profesorDAO.buscarPorNumeroEmpleado(profesor.getNumeroEmpleado().trim());
        if (porNumeroEmpleado != null) {
            ultimoError = "El numero de empleado ya esta registrado.";
            return false;
        }

        Profesor porUsuario = profesorDAO.buscarPorUsuario(profesor.getUsuario().trim());
        if (porUsuario != null) {
            ultimoError = "El usuario ya esta registrado.";
            return false;
        }

        boolean guardado = profesorDAO.guardar(profesor);
        if (!guardado && ultimoError.isEmpty()) {
            String detalleSql = profesorDAO.getUltimoError();
            if (detalleSql != null && !detalleSql.trim().isEmpty()) {
                ultimoError = "No se pudo guardar el profesor en la base de datos: " + detalleSql;
            } else {
                ultimoError = "No se pudo guardar el profesor en la base de datos.";
            }
        }
        return guardado;
    }

    
    // Metodo: obtenerProfesor
    public Profesor obtenerProfesor(int id) {
        return profesorDAO.buscarPorId(id);
    }

    
    // Metodo: buscarPorNumeroEmpleado
    public Profesor buscarPorNumeroEmpleado(String numeroEmpleado) {
        return profesorDAO.buscarPorNumeroEmpleado(numeroEmpleado);
    }

    
    // Metodo: obtenerTodos
    public List<Profesor> obtenerTodos() {
        return profesorDAO.obtenerTodos();
    }

    
    // Metodo: obtenerPorDepartamento
    public List<Profesor> obtenerPorDepartamento(String departamento) {
        return profesorDAO.obtenerPorDepartamento(departamento);
    }

    
    // Metodo: obtenerConHoraConsulta
    public List<Profesor> obtenerConHoraConsulta() {
        return profesorDAO.obtenerConHoraConsulta();
    }

    
    // Metodo: actualizarProfesor
    public boolean actualizarProfesor(Profesor profesor) {
        ultimoError = "";

        if (profesor == null || profesor.getId() <= 0) {
            ultimoError = "Debe seleccionar un profesor valido para actualizar.";
            return false;
        }

        Profesor porCedula = profesorDAO.buscarPorCedula(profesor.getCedula().trim());
        if (porCedula != null && porCedula.getId() != profesor.getId()) {
            ultimoError = "La cedula ya pertenece a otro profesor.";
            return false;
        }

        Profesor porNumeroEmpleado = profesorDAO.buscarPorNumeroEmpleado(profesor.getNumeroEmpleado().trim());
        if (porNumeroEmpleado != null && porNumeroEmpleado.getId() != profesor.getId()) {
            ultimoError = "El numero de empleado ya pertenece a otro profesor.";
            return false;
        }

        Profesor porUsuario = profesorDAO.buscarPorUsuario(profesor.getUsuario().trim());
        if (porUsuario != null && porUsuario.getId() != profesor.getId()) {
            ultimoError = "El usuario ya pertenece a otro profesor.";
            return false;
        }

        boolean actualizado = profesorDAO.actualizar(profesor);
        if (!actualizado && ultimoError.isEmpty()) {
            String detalleSql = profesorDAO.getUltimoError();
            if (detalleSql != null && !detalleSql.trim().isEmpty()) {
                ultimoError = "No se pudo actualizar el profesor en la base de datos: " + detalleSql;
            } else {
                ultimoError = "No se pudo actualizar el profesor en la base de datos.";
            }
        }
        return actualizado;
    }

    // Metodo: getUltimoError
    public String getUltimoError() {
        return ultimoError;
    }

    
    // Metodo: actualizarSalario
    public boolean actualizarSalario(int idProfesor, double nuevoSalario) {
        if (nuevoSalario <= 0) {
            System.err.println("El salario debe ser mayor a cero");
            return false;
        }

        Profesor profesor = profesorDAO.buscarPorId(idProfesor);
        if (profesor != null) {
            profesor.setSalario(nuevoSalario);
            return profesorDAO.actualizar(profesor);
        }
        return false;
    }

    
    // Metodo: eliminarProfesor
    public boolean eliminarProfesor(int id) {
        if (id <= 0) {
            return false;
        }
        return profesorDAO.eliminar(id);
    }

    
    // Metodo: obtenerTotalProfesoresActivos
    public int obtenerTotalProfesoresActivos() {
        List<Profesor> todos = profesorDAO.obtenerTodos();
        return (int) todos.stream().filter(Profesor::isActivo).count();
    }

    
    // Metodo: obtenerTotalPorDepartamento
    public int obtenerTotalPorDepartamento(String departamento) {
        return profesorDAO.obtenerPorDepartamento(departamento).size();
    }
}



