package com.gestion.academica.modelo;


// Clase Profesor

public class Profesor extends Usuario {
    private String numeroEmpleado;
    private String departamento;
    private String especialidad;
    private String titulo;
    private double salario;
    private String horaConsulta;
    // Constructor de la clase
    public Profesor() {
        super();
    }
    public Profesor(String cedula, String nombre, String apellido, String email,
                    String telefono, String direccion, String usuario, String contrasena,
                    String numeroEmpleado, String departamento, String especialidad,
                    String titulo, double salario, String horaConsulta) {
        super(cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena,
                "PROFESOR", true);
        this.numeroEmpleado = numeroEmpleado;
        this.departamento = departamento;
        this.especialidad = especialidad;
        this.titulo = titulo;
        this.salario = salario;
        this.horaConsulta = horaConsulta;
    }
    // Metodo: getNumeroEmpleado
    public String getNumeroEmpleado() {
        return numeroEmpleado;
    }

    // Metodo: setNumeroEmpleado
    public void setNumeroEmpleado(String numeroEmpleado) {
        this.numeroEmpleado = numeroEmpleado;
    }

    // Metodo: getDepartamento
    public String getDepartamento() {
        return departamento;
    }

    // Metodo: setDepartamento
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    // Metodo: getEspecialidad
    public String getEspecialidad() {
        return especialidad;
    }

    // Metodo: setEspecialidad
    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    // Metodo: getTitulo
    public String getTitulo() {
        return titulo;
    }

    // Metodo: setTitulo
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    // Metodo: getSalario
    public double getSalario() {
        return salario;
    }

    // Metodo: setSalario
    public void setSalario(double salario) {
        this.salario = salario;
    }

    // Metodo: getHoraConsulta
    public String getHoraConsulta() {
        return horaConsulta;
    }

    // Metodo: setHoraConsulta
    public void setHoraConsulta(String horaConsulta) {
        this.horaConsulta = horaConsulta;
    }

    
    // Metodo: getCategoria
    public String getCategoria() {
        if (titulo == null || titulo.trim().isEmpty()) {
            return "ASISTENTE";
        }
        if (titulo.equalsIgnoreCase("PhD")) {
            return "TITULAR";
        } else if (titulo.equalsIgnoreCase("Maestria")) {
            return "ASOCIADO";
        } else {
            return "ASISTENTE";
        }
    }

    
    // Metodo: tieneHoraConsulta
    public boolean tieneHoraConsulta() {
        return horaConsulta != null && !horaConsulta.isEmpty();
    }

    @Override
    // Metodo: getResumenRol
    public String getResumenRol() {
        return getNombreCompleto() + " - Profesor de " + departamento +
                " (" + getCategoria() + ")";
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Profesor{" +
                "id=" + getId() +
                ", nombre=" + getNombreCompleto() +
                ", numeroEmpleado='" + numeroEmpleado + '\'' +
                ", departamento='" + departamento + '\'' +
                ", especialidad='" + especialidad + '\'' +
                ", titulo='" + titulo + '\'' +
                ", categoria=" + getCategoria() +
                '}';
    }
}



