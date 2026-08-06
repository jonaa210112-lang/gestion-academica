package com.gestion.academica.util;

import com.gestion.academica.modelo.Usuario;


public final class Sesion {
    private static Usuario usuarioActual;

    // Constructor de la clase
    private Sesion() {
    }

    // Metodo: iniciarSesion
    public static void iniciarSesion(Usuario usuario) {
        usuarioActual = usuario;
    }

    // Metodo: cerrarSesion
    public static void cerrarSesion() {
        usuarioActual = null;
    }

    // Metodo: getUsuarioActual
    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    // Metodo: haySesionActiva
    public static boolean haySesionActiva() {
        return usuarioActual != null;
    }
}


