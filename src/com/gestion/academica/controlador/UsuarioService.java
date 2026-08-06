package com.gestion.academica.controlador;

import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.dao.UsuarioDAO;
import com.gestion.academica.util.AccesoDenegadoException;
import com.gestion.academica.util.ValidacionException;

import java.util.List;


// Clase UsuarioService

public class UsuarioService {
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    
    // Metodo: registrarUsuario
    public boolean registrarUsuario(Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            System.err.println("El nombre del usuario no puede estar vacio");
            return false;
        }

        if (usuarioDAO.existeUsuario(usuario.getUsuario())) {
            System.err.println("El nombre de usuario ya existe");
            return false;
        }

        return usuarioDAO.guardar(usuario);
    }

    
    // Metodo: autenticar
    public Usuario autenticar(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) {
            return null;
        }

        String usuarioNormalizado = usuario.trim();
        if (usuarioNormalizado.isEmpty() || contrasena.isEmpty()) {
            return null;
        }

        return usuarioDAO.buscarPorCredenciales(usuarioNormalizado, contrasena);
    }

    
    // Metodo: autenticarConValidacion
    public Usuario autenticarConValidacion(String usuario, String contrasena) {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new ValidacionException("Debe ingresar el nombre de usuario.");
        }

        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new ValidacionException("Debe ingresar la contrasena.");
        }

        return usuarioDAO.buscarPorCredenciales(usuario.trim(), contrasena);
    }

    
    // Metodo: validarAccesoPorRol
    public void validarAccesoPorRol(Usuario usuario, String... rolesPermitidos) {
        if (usuario == null || usuario.getRol() == null) {
            throw new AccesoDenegadoException("No hay una sesion valida para esta accion.");
        }

        String rolActual = usuario.getRol().toUpperCase();
        for (String rol : rolesPermitidos) {
            if (rolActual.equals(rol.toUpperCase())) {
                return;
            }
        }

        throw new AccesoDenegadoException(
                "El rol " + rolActual + " no tiene permisos para esta accion.");
    }

    
    // Metodo: obtenerUsuarioPorId
    public Usuario obtenerUsuarioPorId(int id) {
        return usuarioDAO.buscarPorId(id);
    }

    
    // Metodo: obtenerTodosLosUsuarios
    public List<Usuario> obtenerTodosLosUsuarios() {
        return usuarioDAO.obtenerTodos();
    }

    
    // Metodo: obtenerPorRol
    public List<Usuario> obtenerPorRol(String rol) {
        return usuarioDAO.obtenerPorRol(rol.toUpperCase());
    }

    
    // Metodo: actualizarUsuario
    public boolean actualizarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() <= 0) {
            return false;
        }
        return usuarioDAO.actualizar(usuario);
    }

    
    // Metodo: eliminarUsuario
    public boolean eliminarUsuario(int id) {
        if (id <= 0) {
            return false;
        }
        return usuarioDAO.eliminar(id);
    }

    
    // Metodo: cambiarContrasena
    public boolean cambiarContrasena(int idUsuario, String nuevaContrasena) {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario != null) {
            usuario.setContrasena(nuevaContrasena);
            return usuarioDAO.actualizar(usuario);
        }
        return false;
    }

    
    // Metodo: existeUsuario
    public boolean existeUsuario(String nombreUsuario) {
        return usuarioDAO.existeUsuario(nombreUsuario);
    }
}



