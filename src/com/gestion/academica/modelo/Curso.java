package com.gestion.academica.modelo;


// Clase Curso

public class Curso {
    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int creditos;
    private int horas;
    private int idProfesor;
    private String nombreProfesor;
    private int capacidad;
    private int estudiantesMatriculados;
    private String estado;
    public Curso() {}
    public Curso(String codigo, String nombre, String descripcion, int creditos,
                 int horas, int idProfesor, String nombreProfesor, int capacidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.creditos = creditos;
        this.horas = horas;
        this.idProfesor = idProfesor;
        this.nombreProfesor = nombreProfesor;
        this.capacidad = capacidad;
        this.estudiantesMatriculados = 0;
        this.estado = "ACTIVO";
    }
    // Metodo: getId
    public int getId() {
        return id;
    }

    // Metodo: setId
    public void setId(int id) {
        this.id = id;
    }

    // Metodo: getCodigo
    public String getCodigo() {
        return codigo;
    }

    // Metodo: setCodigo
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    // Metodo: getNombre
    public String getNombre() {
        return nombre;
    }

    // Metodo: setNombre
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Metodo: getDescripcion
    public String getDescripcion() {
        return descripcion;
    }

    // Metodo: setDescripcion
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    // Metodo: getCreditos
    public int getCreditos() {
        return creditos;
    }

    // Metodo: setCreditos
    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    // Metodo: getHoras
    public int getHoras() {
        return horas;
    }

    // Metodo: setHoras
    public void setHoras(int horas) {
        this.horas = horas;
    }

    // Metodo: getIdProfesor
    public int getIdProfesor() {
        return idProfesor;
    }

    // Metodo: setIdProfesor
    public void setIdProfesor(int idProfesor) {
        this.idProfesor = idProfesor;
    }

    // Metodo: getNombreProfesor
    public String getNombreProfesor() {
        return nombreProfesor;
    }

    // Metodo: setNombreProfesor
    public void setNombreProfesor(String nombreProfesor) {
        this.nombreProfesor = nombreProfesor;
    }

    // Metodo: getCapacidad
    public int getCapacidad() {
        return capacidad;
    }

    // Metodo: setCapacidad
    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    // Metodo: getEstudiantesMatriculados
    public int getEstudiantesMatriculados() {
        return estudiantesMatriculados;
    }

    // Metodo: setEstudiantesMatriculados
    public void setEstudiantesMatriculados(int estudiantesMatriculados) {
        this.estudiantesMatriculados = estudiantesMatriculados;
    }

    // Metodo: getEstado
    public String getEstado() {
        return estado;
    }

    // Metodo: setEstado
    public void setEstado(String estado) {
        this.estado = estado;
    }

    
    // Metodo: hayCapacidad
    public boolean hayCapacidad() {
        return estudiantesMatriculados < capacidad;
    }

    
    // Metodo: getCuposDisponibles
    public int getCuposDisponibles() {
        return capacidad - estudiantesMatriculados;
    }

    
    // Metodo: getPorcentajeOcupacion
    public double getPorcentajeOcupacion() {
        return (double) estudiantesMatriculados / capacidad * 100;
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Curso{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", profesor='" + nombreProfesor + '\'' +
                ", creditos=" + creditos +
                ", matriculados=" + estudiantesMatriculados +
                "/" + capacidad +
                ", estado='" + estado + '\'' +
                '}';
    }
}



