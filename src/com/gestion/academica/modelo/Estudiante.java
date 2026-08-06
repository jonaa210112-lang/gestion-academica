package com.gestion.academica.modelo;


// Clase Estudiante

public class Estudiante extends Usuario {
    private String matricula;
    private String carrera;
    private int semestre;
    private double promedio;
    private String fechaIngreso;
    // Constructor de la clase
    public Estudiante() {
        super();
    }
    public Estudiante(String cedula, String nombre, String apellido, String email,
                      String telefono, String direccion, String usuario, String contrasena,
                      String matricula, String carrera, int semestre, double promedio,
                      String fechaIngreso) {
        super(cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena,
                "ESTUDIANTE", true);
        this.matricula = matricula;
        this.carrera = carrera;
        this.semestre = semestre;
        this.promedio = promedio;
        this.fechaIngreso = fechaIngreso;
    }
    // Metodo: getMatricula
    public String getMatricula() {
        return matricula;
    }

    // Metodo: setMatricula
    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    // Metodo: getCarrera
    public String getCarrera() {
        return carrera;
    }

    // Metodo: setCarrera
    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    // Metodo: getSemestre
    public int getSemestre() {
        return semestre;
    }

    // Metodo: setSemestre
    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    // Metodo: getPromedio
    public double getPromedio() {
        return promedio;
    }

    // Metodo: setPromedio
    public void setPromedio(double promedio) {
        this.promedio = promedio;
    }

    // Metodo: getFechaIngreso
    public String getFechaIngreso() {
        return fechaIngreso;
    }

    // Metodo: setFechaIngreso
    public void setFechaIngreso(String fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    
    // Metodo: getEstadoAcademico
    public String getEstadoAcademico() {
        if (promedio >= 8.0) {
            return "BUENO";
        } else if (estaEnRiesgo()) {
            return "BAJO";
        } else {
            return "REGULAR";
        }
    }

    
    // Metodo: estaEnRiesgo
    public boolean estaEnRiesgo() {
        return promedio < 6.0;
    }

    @Override
    // Metodo: getResumenRol
    public String getResumenRol() {
        return getNombreCompleto() + " - Estudiante de " + carrera +
                " (Semestre " + semestre + ") - Estado: " + getEstadoAcademico();
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Estudiante{" +
                "id=" + getId() +
                ", nombre=" + getNombreCompleto() +
                ", matricula='" + matricula + '\'' +
                ", carrera='" + carrera + '\'' +
                ", semestre=" + semestre +
                ", promedio=" + promedio +
                ", estadoAcademico=" + getEstadoAcademico() +
                '}';
    }
}



