package com.gestion.academica.dao;

import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Clase UsuarioDAO

public class UsuarioDAO {

    
    // Metodo: guardar
    public boolean guardar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario.getCedula());
            pstmt.setString(2, usuario.getNombre());
            pstmt.setString(3, usuario.getApellido());
            pstmt.setString(4, usuario.getEmail());
            pstmt.setString(5, usuario.getTelefono());
            pstmt.setString(6, usuario.getDireccion());
            pstmt.setString(7, usuario.getUsuario());
            pstmt.setString(8, usuario.getContrasena());
            pstmt.setString(9, usuario.getRol());
            pstmt.setBoolean(10, usuario.isActivo());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al guardar usuario: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: buscarPorId
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearResultado(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar usuario: " + e.getMessage());
        }
        return null;
    }

    
    // Metodo: buscarPorCredenciales
    public Usuario buscarPorCredenciales(String usuario, String contrasena) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Usuario usuarioBase = buscarPorCredencialesEnTabla(conn, "usuarios", usuario, contrasena, null);
            if (usuarioBase != null) {
                return usuarioBase;
            }

            Usuario profesor = buscarPorCredencialesEnTabla(conn, "profesores", usuario, contrasena, "PROFESOR");
            if (profesor != null) {
                return profesor;
            }

            return buscarPorCredencialesEnTabla(conn, "estudiantes", usuario, contrasena, "ESTUDIANTE");
        } catch (SQLException e) {
            System.err.println("Error al buscar credenciales: " + e.getMessage());
            throw new IllegalStateException("No fue posible autenticar contra MySQL: " + e.getMessage(), e);
        }
    }

    private Usuario buscarPorCredencialesEnTabla(Connection conn, String tabla, String usuario, String contrasena, String rolForzado)
            throws SQLException {
        boolean tieneActivo = tieneColumnaActivo(conn, tabla);
        String sql = "SELECT * FROM " + tabla + " WHERE usuario = ? AND contrasena = ?" +
                (tieneActivo ? " AND activo = true" : "");

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuario);
            pstmt.setString(2, contrasena);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    if ("usuarios".equals(tabla)) {
                        return mapearResultado(rs);
                    }
                    return mapearResultadoBase(rs, rolForzado);
                }
            }
        }

        return null;
    }

    // Metodo: tieneColumnaActivo
    private boolean tieneColumnaActivo(Connection conn, String tabla) {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getColumns(conn.getCatalog(), null, tabla, "activo")) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    
    // Metodo: obtenerTodos
    public List<Usuario> obtenerTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                usuarios.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    
    // Metodo: obtenerPorRol
    public List<Usuario> obtenerPorRol(String rol) {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE rol = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, rol);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                usuarios.add(mapearResultado(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios por rol: " + e.getMessage());
        }
        return usuarios;
    }

    
    // Metodo: actualizar
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET cedula = ?, nombre = ?, apellido = ?, email = ?, " +
                    "telefono = ?, direccion = ?, usuario = ?, contrasena = ?, rol = ?, activo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario.getCedula());
            pstmt.setString(2, usuario.getNombre());
            pstmt.setString(3, usuario.getApellido());
            pstmt.setString(4, usuario.getEmail());
            pstmt.setString(5, usuario.getTelefono());
            pstmt.setString(6, usuario.getDireccion());
            pstmt.setString(7, usuario.getUsuario());
            pstmt.setString(8, usuario.getContrasena());
            pstmt.setString(9, usuario.getRol());
            pstmt.setBoolean(10, usuario.isActivo());
            pstmt.setInt(11, usuario.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: eliminar
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    
    // Metodo: existeUsuario
    public boolean existeUsuario(String usuario) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar usuario: " + e.getMessage());
        }
        return false;
    }

    
    private Usuario mapearResultado(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(obtenerEnteroSeguro(rs, "id", "id_usuario", "id_estudiante", "id_profesor", "id_pasajero"));
        usuario.setCedula(obtenerTextoSeguro(rs, "cedula"));
        usuario.setNombre(obtenerTextoSeguro(rs, "nombre"));
        usuario.setApellido(obtenerTextoSeguro(rs, "apellido"));
        usuario.setEmail(obtenerTextoSeguro(rs, "email", "correo"));
        usuario.setTelefono(obtenerTextoSeguro(rs, "telefono"));
        usuario.setDireccion(obtenerTextoSeguro(rs, "direccion"));
        usuario.setUsuario(obtenerTextoSeguro(rs, "usuario"));
        usuario.setContrasena(obtenerTextoSeguro(rs, "contrasena"));
        usuario.setRol(obtenerTextoSeguro(rs, "rol"));
        usuario.setActivo(obtenerActivoSeguro(rs));
        return usuario;
    }

    private Usuario mapearResultadoBase(ResultSet rs, String rolForzado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(obtenerEnteroSeguro(rs, "id", "id_usuario", "id_estudiante", "id_profesor", "id_pasajero"));
        usuario.setCedula(obtenerTextoSeguro(rs, "cedula"));
        usuario.setNombre(obtenerTextoSeguro(rs, "nombre"));
        usuario.setApellido(obtenerTextoSeguro(rs, "apellido"));
        usuario.setEmail(obtenerTextoSeguro(rs, "email", "correo"));
        usuario.setTelefono(obtenerTextoSeguro(rs, "telefono"));
        usuario.setDireccion(obtenerTextoSeguro(rs, "direccion"));
        usuario.setUsuario(obtenerTextoSeguro(rs, "usuario"));
        usuario.setContrasena(obtenerTextoSeguro(rs, "contrasena"));
        usuario.setRol(rolForzado);
        usuario.setActivo(obtenerActivoSeguro(rs));
        return usuario;
    }

    private boolean obtenerActivoSeguro(ResultSet rs) throws SQLException {
        try {
            rs.findColumn("activo");
            return rs.getBoolean("activo");
        } catch (SQLException ex) {
            try {
                rs.findColumn("estado");
                return rs.getBoolean("estado");
            } catch (SQLException ex2) {
                return true;
            }
        }
    }

    private String obtenerTextoSeguro(ResultSet rs, String... columnas) throws SQLException {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                String valor = rs.getString(columna);
                return valor != null ? valor : "";
            } catch (SQLException ex) {
            }
        }
        return "";
    }

    private int obtenerEnteroSeguro(ResultSet rs, String... columnas) throws SQLException {
        for (String columna : columnas) {
            try {
                rs.findColumn(columna);
                return rs.getInt(columna);
            } catch (SQLException ex) {
            }
        }
        return 0;
    }
}



