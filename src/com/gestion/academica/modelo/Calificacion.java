package com.gestion.academica.modelo;


// Clase Calificacion

public class Calificacion {
    private int id;
    private int idMatricula;
    private int idEstudiante;
    private String nombreEstudiante;
    private int idCurso;
    private String nombreCurso;
    private double parcial1;
    private double parcial2;
    private double parcial3;
    private double trabajos;
    private double participacion;
    private double examenFinal;
    private double notaFinal;
    private String estado;
    // Constructor de la clase
    public Calificacion() {
        this.parcial1 = 0.0;
        this.parcial2 = 0.0;
        this.parcial3 = 0.0;
        this.trabajos = 0.0;
        this.participacion = 0.0;
        this.examenFinal = 0.0;
        this.notaFinal = 0.0;
        this.estado = "ACTIVA";
    }
    public Calificacion(int idMatricula, int idEstudiante, String nombreEstudiante,
                       int idCurso, String nombreCurso) {
        this();
        this.idMatricula = idMatricula;
        this.idEstudiante = idEstudiante;
        this.nombreEstudiante = nombreEstudiante;
        this.idCurso = idCurso;
        this.nombreCurso = nombreCurso;
    }
    // Metodo: getId
    public int getId() {
        return id;
    }

    // Metodo: setId
    public void setId(int id) {
        this.id = id;
    }

    // Metodo: getIdMatricula
    public int getIdMatricula() {
        return idMatricula;
    }

    // Metodo: setIdMatricula
    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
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

    // Metodo: getParcial1
    public double getParcial1() {
        return parcial1;
    }

    // Metodo: setParcial1
    public void setParcial1(double parcial1) {
        this.parcial1 = validarNota(parcial1);
    }

    // Metodo: getParcial2
    public double getParcial2() {
        return parcial2;
    }

    // Metodo: setParcial2
    public void setParcial2(double parcial2) {
        this.parcial2 = validarNota(parcial2);
    }

    // Metodo: getParcial3
    public double getParcial3() {
        return parcial3;
    }

    // Metodo: setParcial3
    public void setParcial3(double parcial3) {
        this.parcial3 = validarNota(parcial3);
    }

    // Metodo: getTrabajos
    public double getTrabajos() {
        return trabajos;
    }

    // Metodo: setTrabajos
    public void setTrabajos(double trabajos) {
        this.trabajos = validarNota(trabajos);
    }

    // Metodo: getParticipacion
    public double getParticipacion() {
        return participacion;
    }

    // Metodo: setParticipacion
    public void setParticipacion(double participacion) {
        this.participacion = validarNota(participacion);
    }

    // Metodo: getExamenFinal
    public double getExamenFinal() {
        return examenFinal;
    }

    // Metodo: setExamenFinal
    public void setExamenFinal(double examenFinal) {
        this.examenFinal = validarNota(examenFinal);
    }

    // Metodo: getNotaFinal
    public double getNotaFinal() {
        return notaFinal;
    }

    // Metodo: setNotaFinal
    public void setNotaFinal(double notaFinal) {
        this.notaFinal = validarNota(notaFinal);
    }

    // Metodo: getEstado
    public String getEstado() {
        return estado;
    }

    // Metodo: setEstado
    public void setEstado(String estado) {
        this.estado = estado;
    }

    
    // Metodo: validarNota
    private double validarNota(double nota) {
        if (nota >= 0.0 && nota <= 10.0) {
            return nota;
        }
        return 0.0;
    }

    
    // Metodo: calcularNotaFinal
    public double calcularNotaFinal() {
        double promedioParciales = (parcial1 + parcial2 + parcial3) / 3.0;
        notaFinal = (promedioParciales * 0.30) + (trabajos * 0.20) +
                   (participacion * 0.10) + (examenFinal * 0.40);
        return Math.round(notaFinal * 100.0) / 100.0;
    }

    
    // Metodo: getLetraCalificacion
    public char getLetraCalificacion() {
        if (notaFinal >= 9.0) return 'A';
        if (notaFinal >= 8.0) return 'B';
        if (notaFinal >= 7.0) return 'C';
        if (notaFinal >= 6.0) return 'D';
        return 'F';
    }

    
    // Metodo: aprobo
    public boolean aprobo() {
        return notaFinal >= 6.0;
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Calificacion{" +
                "id=" + id +
                ", estudiante='" + nombreEstudiante + '\'' +
                ", curso='" + nombreCurso + '\'' +
                ", notaFinal=" + notaFinal +
                ", letraCalificacion=" + getLetraCalificacion() +
                ", resultado=" + (aprobo() ? "APROBADO" : "REPROBADO") +
                '}';
    }
}



