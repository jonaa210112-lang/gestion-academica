package com.gestion.academica.modelo;


// Clase Usuario

public class Usuario {
    private int id;
    private String cedula;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;
    private String usuario;
    private String contrasena;
    private String rol;
    private boolean activo;
    public Usuario() {}
    public Usuario(String cedula, String nombre, String apellido, String email,
                   String telefono, String direccion, String usuario, String contrasena,
                   String rol, boolean activo) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = activo;
    }
    // Metodo: getId
    public int getId() {
        return id;
    }

    // Metodo: setId
    public void setId(int id) {
        this.id = id;
    }

    // Metodo: getCedula
    public String getCedula() {
        return cedula;
    }

    // Metodo: setCedula
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    // Metodo: getNombre
    public String getNombre() {
        return nombre;
    }

    // Metodo: setNombre
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Metodo: getApellido
    public String getApellido() {
        return apellido;
    }

    // Metodo: setApellido
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    // Metodo: getEmail
    public String getEmail() {
        return email;
    }

    // Metodo: setEmail
    public void setEmail(String email) {
        this.email = email;
    }

    // Metodo: getTelefono
    public String getTelefono() {
        return telefono;
    }

    // Metodo: setTelefono
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Metodo: getDireccion
    public String getDireccion() {
        return direccion;
    }

    // Metodo: setDireccion
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Metodo: getUsuario
    public String getUsuario() {
        return usuario;
    }

    // Metodo: setUsuario
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    // Metodo: getContrasena
    public String getContrasena() {
        return contrasena;
    }

    // Metodo: setContrasena
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // Metodo: getRol
    public String getRol() {
        return rol;
    }

    // Metodo: setRol
    public void setRol(String rol) {
        this.rol = rol;
    }

    // Metodo: isActivo
    public boolean isActivo() {
        return activo;
    }

    // Metodo: setActivo
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    
    // Metodo: getNombreCompleto
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    
    // Metodo: getResumenRol
    public String getResumenRol() {
        return getNombreCompleto() + " - Rol: " + rol;
    }

    @Override
    // Metodo: toString
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", cedula='" + cedula + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellido='" + apellido + '\'' +
                ", email='" + email + '\'' +
                ", telefono='" + telefono + '\'' +
                ", rol='" + rol + '\'' +
                ", activo=" + activo +
                '}';
    }
}



