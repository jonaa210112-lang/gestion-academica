package com.gestion.academica.vista;

import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.controlador.UsuarioService;
import com.gestion.academica.util.AccesoDenegadoException;
import com.gestion.academica.util.Sesion;
import com.gestion.academica.util.Utils;
import com.gestion.academica.util.ValidacionException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Clase LoginPanel
public class LoginPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int MAX_INTENTOS_FALLIDOS = 5;
    private static final int BLOQUEO_SEGUNDOS = 30;

    private static final Color AZUL_OSCURO = new Color(13, 71, 161);
    private static final Color AZUL_CLARO  = new Color(33, 150, 243);
    private static final Color BLANCO      = Color.WHITE;
    private static final Color GRIS_FONDO  = new Color(236, 239, 241);
    private static final Color GRIS_TEXTO  = new Color(97, 97, 97);
    private static final Color VERDE_BTN   = new Color(21, 101, 192);

    private JTextField     txtUsuario;
    private JPasswordField txtContrasena;
    private JButton        btnLogin;
    private JButton        btnSalir;
    private MainFrame      mainFrame;
    private UsuarioService usuarioService = new UsuarioService();
    private int            intentosFallidos = 0;

    // Constructor de la clase
    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initializeComponents();
    }

    // Metodo: initializeComponents
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(GRIS_FONDO);
        JPanel panelIzquierdo = new JPanel(new GridBagLayout());
        panelIzquierdo.setBackground(AZUL_OSCURO);
        panelIzquierdo.setPreferredSize(new Dimension(320, 0));

        GridBagConstraints gLeft = new GridBagConstraints();
        gLeft.gridx = 0; gLeft.gridy = 0;
        gLeft.insets = new Insets(0, 20, 10, 20);

        JLabel iconoAcademico = new JLabel("\uD83C\uDFEB", SwingConstants.CENTER);
        iconoAcademico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        iconoAcademico.setForeground(BLANCO);
        panelIzquierdo.add(iconoAcademico, gLeft);

        gLeft.gridy = 1;
        JLabel lblBienvenida = new JLabel("<html><div style='text-align:center;'>Sistema de<br>Gestion Academica</div></html>", SwingConstants.CENTER);
        lblBienvenida.setFont(new Font("Arial", Font.BOLD, 20));
        lblBienvenida.setForeground(BLANCO);
        panelIzquierdo.add(lblBienvenida, gLeft);

        gLeft.gridy = 2; gLeft.insets = new Insets(10, 20, 0, 20);
        JLabel lblDesc = new JLabel("<html><div style='text-align:center;color:#bbdefb;font-size:11px;'>Plataforma de administracion<br>universitaria</div></html>", SwingConstants.CENTER);
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(187, 222, 251));
        panelIzquierdo.add(lblDesc, gLeft);

        add(panelIzquierdo, BorderLayout.WEST);
        JPanel panelDerecho = new JPanel(new GridBagLayout());
        panelDerecho.setBackground(BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 30, 8, 30);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        gbc.insets = new Insets(30, 30, 4, 30);
        JLabel lblTitulo = new JLabel("Iniciar Sesion");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(AZUL_OSCURO);
        panelDerecho.add(lblTitulo, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 30, 20, 30);
        JLabel lblSub = new JLabel("Ingrese sus credenciales para continuar");
        lblSub.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSub.setForeground(GRIS_TEXTO);
        panelDerecho.add(lblSub, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(4, 30, 2, 30);
        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 12));
        lblUsuario.setForeground(AZUL_OSCURO);
        panelDerecho.add(lblUsuario, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(0, 30, 12, 30);
        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        txtUsuario.setPreferredSize(new Dimension(280, 38));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 189, 189), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        panelDerecho.add(txtUsuario, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(4, 30, 2, 30);
        JLabel lblClave = new JLabel("Contrasena");
        lblClave.setFont(new Font("Arial", Font.BOLD, 12));
        lblClave.setForeground(AZUL_OSCURO);
        panelDerecho.add(lblClave, gbc);

        gbc.gridy = 5; gbc.insets = new Insets(0, 30, 20, 30);
        txtContrasena = new JPasswordField();
        txtContrasena.setFont(new Font("Arial", Font.PLAIN, 13));
        txtContrasena.setPreferredSize(new Dimension(280, 38));
        txtContrasena.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 189, 189), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        panelDerecho.add(txtContrasena, gbc);
        gbc.gridy = 6; gbc.insets = new Insets(4, 30, 6, 30);
        btnLogin = new JButton("Ingresar al Sistema");
        btnLogin.setBackground(VERDE_BTN);
        btnLogin.setForeground(BLANCO);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setPreferredSize(new Dimension(280, 42));
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(new LoginListener());
        panelDerecho.add(btnLogin, gbc);
        gbc.gridy = 7; gbc.insets = new Insets(0, 30, 30, 30);
        btnSalir = new JButton("Salir");
        btnSalir.setBackground(GRIS_FONDO);
        btnSalir.setForeground(GRIS_TEXTO);
        btnSalir.setFont(new Font("Arial", Font.PLAIN, 12));
        btnSalir.setPreferredSize(new Dimension(280, 36));
        btnSalir.setBorder(BorderFactory.createLineBorder(new Color(189, 189, 189)));
        btnSalir.setFocusPainted(false);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.addActionListener(e -> System.exit(0));
        panelDerecho.add(btnSalir, gbc);

        add(panelDerecho, BorderLayout.CENTER);

        txtUsuario.addActionListener(new LoginListener());
        txtContrasena.addActionListener(new LoginListener());
    }

    private class LoginListener implements ActionListener {
        @Override
        // Metodo: actionPerformed
        public void actionPerformed(ActionEvent e) {
            String usuario = txtUsuario.getText().trim();
            String contrasena = new String(txtContrasena.getPassword());

            if (Utils.isEmpty(usuario) || Utils.isEmpty(contrasena)) {
                Utils.showError("Error de Validacion", "Usuario y contrasena son requeridos");
                return;
            }

            Usuario usuarioAutenticado;
            try {
                usuarioAutenticado = usuarioService.autenticarConValidacion(usuario, contrasena);
                if (usuarioAutenticado != null) {
                    usuarioService.validarAccesoPorRol(usuarioAutenticado, "ADMIN", "PROFESOR", "ESTUDIANTE");
                }
            } catch (ValidacionException | AccesoDenegadoException ex) {
                Utils.showError("Acceso denegado", ex.getMessage());
                return;
            } catch (IllegalStateException ex) {
                Utils.showError("Error de conexion",
                    "No se pudo conectar contra MySQL.\n" + ex.getMessage());
                return;
            }

            if (usuarioAutenticado != null) {
                intentosFallidos = 0;
                Utils.showInfo("Bienvenido", "Bienvenido, " + usuarioAutenticado.getUsuario() + ".");
                Sesion.iniciarSesion(usuarioAutenticado);
                mostrarPanelPrincipal(usuarioAutenticado);
            } else {
                intentosFallidos++;
                int intentosRestantes = MAX_INTENTOS_FALLIDOS - intentosFallidos;
                Utils.showError("Error de Autenticacion",
                    "Usuario o contrasena incorrectos" +
                    (intentosRestantes > 0 ? "\nIntentos restantes: " + intentosRestantes : ""));
                txtContrasena.setText("");
                if (intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
                    bloquearLoginTemporalmente();
                }
            }
        }
    }

    // Metodo: bloquearLoginTemporalmente
    private void bloquearLoginTemporalmente() {
        btnLogin.setEnabled(false);
        txtUsuario.setEnabled(false);
        txtContrasena.setEnabled(false);
        Utils.showError("Acceso bloqueado",
            "Has superado el maximo de intentos.\nIntenta nuevamente en " + BLOQUEO_SEGUNDOS + " segundos.");
        Timer timer = new Timer(BLOQUEO_SEGUNDOS * 1000, e -> {
            intentosFallidos = 0;
            btnLogin.setEnabled(true);
            txtUsuario.setEnabled(true);
            txtContrasena.setEnabled(true);
            txtUsuario.requestFocusInWindow();
        });
        timer.setRepeats(false);
        timer.start();
    }

    // Metodo: mostrarPanelPrincipal
    private void mostrarPanelPrincipal(Usuario usuario) {
        mainFrame.setContentPane(new DashboardPanel(mainFrame, usuario));
        mainFrame.revalidate();
        mainFrame.repaint();
    }
}

