package com.gestion.academica.modelo;


// Clase Matricula

public class Matricula {
    private int id;
    private int idEstudiante;
    private String nombreEstudiante;
    private int idCurso;
    private String nombreCurso;
    private String fechaMatricula;
    private String estado;
    private double notaFinal;
    public Matricula() {}
    public Matricula(int idEstudiante, String nombreEstudiante, int idCurso,
                     String nombreCurso, String fechaMatricula) {
        this.idEstudiante = idEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.idCurso = idCurso;
        this.nombreCurso = nombreCurso;
        this.fechaMatricula = fechaMatricula;
        this.estado = "ACTIVA";
        this.notaFinal = 0.0;
    }
    // Metodo: getId
    public int getId() {
        return id;
    }

    // Metodo: setId
    public void setId(int id) {
        this.id = id;
    }

    // Metodo: getIdEstudiante
    public int getIdEstudiante() {
        return idEstudiante;
    }

    // Metodo: setIdEstudiante
    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    // Metodo: getNombreEstudiante
    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    // Metodo: setNombreEstudiante
    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    // Metodo: getIdCurso
    public int getIdCurso() {
        return idCurso;
    }

    // Metodo: setIdCurso
    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    // Metodo: getNombreCurso
    public String getNombreCurso() {
        return nombreCurso;
    }

    // Metodo: setNombreCurso
    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    // Metodo: getFechaMatricula
    public String getFechaMatricula() {
        return fechaMatricula;
    }

    // Metodo: setFechaMatricula
    public void setFechaMatricula(String fechaMatricula) {
        this.fechaMatricula = fechaMatricula;
    }

    // Metodo: getEstado
    public String getEstado() {
        return estado;
    }

    // Metodo: setEstado
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Metodo: getNotaFinal
    public double getNotaFinal() {
        return notaFinal;
    }

    // Metodo: setNotaFinal
    public void setNotaFinal(double notaFinal) {
        this.notaFinal = notaFinal;
    }

    
    // Metodo: estaActiva
    public boolean estaActiva() {
        return estado.equalsIgnoreCase("ACTIVA");
    }

    
    // Metodo: retirar
    public void retirar() {
        this.estado = "RETIRADA";
    }

    
    // Metodo: getResultado
    public String getResultado() {
        if (notaFinal >= 6.0) {
            return "APROBADO";
        } else {
            return "REPROBADO";
        }
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Matricula{" +
                "id=" + id +
                ", estudiante='" + nombreEstudiante + '\'' +
                ", curso='" + nombreCurso + '\'' +
                ", fechaMatricula='" + fechaMatricula + '\'' +
                ", estado='" + estado + '\'' +
                ", notaFinal=" + notaFinal +
                ", resultado=" + getResultado() +
                '}';
    }
}



