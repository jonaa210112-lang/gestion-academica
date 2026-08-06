package com.gestion.academica.vista;

import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.controlador.*;
import com.gestion.academica.util.AccesoDenegadoException;
import com.gestion.academica.util.Sesion;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Clase DashboardPanel
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color AZUL_OSCURO  = new Color(13, 71, 161);
    private static final Color AZUL_MEDIO   = new Color(25, 118, 210);
    private static final Color BLANCO       = Color.WHITE;
    private static final Color GRIS_FONDO   = new Color(245, 245, 245);
    private static final Color GRIS_BORDE   = new Color(224, 224, 224);

    private MainFrame mainFrame;
    private Usuario usuarioActual;
    private JTabbedPane tabbedPane;

    private EstudianteService  estudianteService  = new EstudianteService();
    private ProfesorService    profesorService    = new ProfesorService();
    private CursoService       cursoService       = new CursoService();
    private MatriculaService   matriculaService   = new MatriculaService();

    // Constructor de la clase
    public DashboardPanel(MainFrame mainFrame, Usuario usuario) {
        this.mainFrame = mainFrame;
        this.usuarioActual = usuario;
        if (this.usuarioActual == null) {
            throw new IllegalArgumentException("No existe una sesion activa para abrir el dashboard.");
        }
        initializeComponents();
    }

    // Metodo: initializeComponents
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(GRIS_FONDO);
        add(createHeaderPanel(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 13));
        tabbedPane.setBackground(BLANCO);
        tabbedPane.setBorder(new EmptyBorder(6, 6, 6, 6));
        setupTabs();
        add(tabbedPane, BorderLayout.CENTER);
    }

    // Metodo: createHeaderPanel
    private JPanel createHeaderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AZUL_OSCURO);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AZUL_OSCURO);
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        infoPanel.setOpaque(false);

        JLabel lblTitulo = new JLabel("Sistema de Gestion Academica");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitulo.setForeground(BLANCO);

        JLabel lblSep = new JLabel("   |   ");
        lblSep.setForeground(new Color(144, 164, 198));

        JLabel lblUsuario = new JLabel("\uD83D\uDC64 " + usuarioActual.getUsuario()
                + "   (" + obtenerNombreRol(usuarioActual.getRol()) + ")");
        lblUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        lblUsuario.setForeground(new Color(187, 222, 251));

        infoPanel.add(lblTitulo);
        infoPanel.add(lblSep);
        infoPanel.add(lblUsuario);
        bar.add(infoPanel, BorderLayout.WEST);

        JButton btnSalir = new JButton("Cerrar Sesion");
        btnSalir.setBackground(new Color(239, 83, 80));
        btnSalir.setForeground(BLANCO);
        btnSalir.setFont(new Font("Arial", Font.BOLD, 12));
        btnSalir.setFocusPainted(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSalir.setBorder(new EmptyBorder(8, 18, 8, 18));
        btnSalir.addActionListener(e -> cerrarSesion());
        bar.add(btnSalir, BorderLayout.EAST);

        wrapper.add(bar, BorderLayout.CENTER);
        JPanel linea = new JPanel();
        linea.setBackground(AZUL_MEDIO);
        linea.setPreferredSize(new Dimension(0, 3));
        wrapper.add(linea, BorderLayout.SOUTH);

        return wrapper;
    }

    // Metodo: setupTabs
    private void setupTabs() {
        tabbedPane.addTab("  Inicio  ", createHomeTab());
        agregarTabSeguro("  Estudiantes  ", this::createEstudiantesTab);
        agregarTabSeguro("  Profesores  ", this::createProfesoresTab);
        agregarTabSeguro("  Cursos  ", this::createCursosTab);
        agregarTabSeguro("  Matriculas  ", this::createMatriculasTab);
        agregarTabSeguro("  Calificaciones  ", this::createCalificacionesTab);
        tabbedPane.addTab("  Mi Perfil  ", createPerfilTab());
    }

    // Metodo: agregarTabSeguro
    private void agregarTabSeguro(String titulo, java.util.function.Supplier<JPanel> panelFactory) {
        try {
            tabbedPane.addTab(titulo, panelFactory.get());
        } catch (AccesoDenegadoException ex) {
            System.err.println("Acceso denegado a pestaña '" + titulo.trim() + "': " + ex.getMessage());
        }
    }

    // Metodo: createHomeTab
    private JPanel createHomeTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(GRIS_FONDO);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel lblWelcome = new JLabel("Panel de Inicio");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setForeground(AZUL_OSCURO);
        lblWelcome.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(lblWelcome, BorderLayout.NORTH);
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 16, 16));
        statsPanel.setBackground(GRIS_FONDO);

        statsPanel.add(createStatCard("Total Estudiantes",
            String.valueOf(estudianteService.obtenerTotalEstudiantesActivos()),
            new Color(30, 136, 229), "\uD83C\uDF93"));
        statsPanel.add(createStatCard("Total Profesores",
            String.valueOf(profesorService.obtenerTotalProfesoresActivos()),
            new Color(56, 142, 60), "\uD83D\uDC68\u200D\uD83C\uDFEB"));
        statsPanel.add(createStatCard("Total Cursos",
            String.valueOf(cursoService.obtenerTotalCursosActivos()),
            new Color(123, 31, 162), "\uD83D\uDCDA"));
        statsPanel.add(createStatCard("Matriculas Activas",
            String.valueOf(matriculaService.obtenerTotalMatriculasActivas()),
            new Color(230, 81, 0), "\uD83D\uDCCB"));
        statsPanel.add(createStatCard("Est. en Riesgo",
            String.valueOf(estudianteService.obtenerTotalEnRiesgo()),
            new Color(198, 40, 40), "\u26A0\uFE0F"));
        statsPanel.add(createStatCard("Ocupacion Promedio",
            String.format("%.1f%%", cursoService.obtenerTasaOcupacionPromedio()),
            new Color(0, 131, 143), "\uD83D\uDCCA"));

        panel.add(statsPanel, BorderLayout.CENTER);
        return panel;
    }

    // Metodo: createStatCard
    private JPanel createStatCard(String titulo, String valor, Color colorAcento, String icono) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BLANCO);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GRIS_BORDE, 1),
            new EmptyBorder(16, 18, 16, 18)
        ));
        JPanel topBar = new JPanel();
        topBar.setBackground(colorAcento);
        topBar.setPreferredSize(new Dimension(0, 5));
        card.add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(8, 6));
        content.setBackground(BLANCO);
        content.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel lblIcono = new JLabel(icono, SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        lblIcono.setForeground(colorAcento);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Arial", Font.BOLD, 30));
        lblValor.setForeground(colorAcento);

        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(new Font("Arial", Font.PLAIN, 11));
        lblTitulo.setForeground(new Color(117, 117, 117));

        content.add(lblIcono, BorderLayout.EAST);
        content.add(lblValor, BorderLayout.CENTER);
        content.add(lblTitulo, BorderLayout.SOUTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // Metodo: createEstudiantesTab
    private JPanel createEstudiantesTab() {
        validarAccesoModulo("Estudiantes", "ADMIN", "PROFESOR");
        return new EstudiantesPanel(usuarioActual);
    }

    // Metodo: createProfesoresTab
    private JPanel createProfesoresTab() {
        validarAccesoModulo("Profesores", "ADMIN");
        return new ProfesoresPanel();
    }

    // Metodo: createCursosTab
    private JPanel createCursosTab() {
        validarAccesoModulo("Cursos", "ADMIN", "PROFESOR");
        return new CursosPanel(usuarioActual);
    }

    // Metodo: createMatriculasTab
    private JPanel createMatriculasTab() {
        validarAccesoModulo("Matriculas", "ADMIN", "PROFESOR", "ESTUDIANTE");
        return new MatriculasPanel(usuarioActual);
    }

    // Metodo: createCalificacionesTab
    private JPanel createCalificacionesTab() {
        validarAccesoModulo("Calificaciones", "ADMIN", "PROFESOR", "ESTUDIANTE");
        return new CalificacionesPanel(usuarioActual);
    }

    // Metodo: validarAccesoModulo
    private void validarAccesoModulo(String modulo, String... rolesPermitidos) {
        String rolActual = usuarioActual.getRol() == null ? "" : usuarioActual.getRol().toUpperCase();
        for (String rol : rolesPermitidos) {
            if (rolActual.equals(rol.toUpperCase())) return;
        }
        throw new AccesoDenegadoException("No tiene acceso al modulo " + modulo + ".");
    }

    // Metodo: obtenerNombreRol
    private String obtenerNombreRol(String rol) {
        if (rol == null) return "Sin rol";
        switch (rol.toUpperCase()) {
            case "ADMIN":      return "Administrador";
            case "PROFESOR":   return "Profesor";
            case "ESTUDIANTE": return "Estudiante";
            default:           return rol;
        }
    }

    // Metodo: createPerfilTab
    private JPanel createPerfilTab() {
        JPanel outer = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        outer.setBackground(GRIS_FONDO);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BLANCO);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GRIS_BORDE),
            new EmptyBorder(24, 32, 24, 32)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 8, 6, 8);

        JLabel lblTitulo = new JLabel("Mi Perfil");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(AZUL_OSCURO);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 8, 16, 8);
        card.add(lblTitulo, gbc);

        gbc.gridwidth = 1; gbc.insets = new Insets(6, 8, 6, 8);
        String[][] campos = {
            {"Usuario:", usuarioActual.getUsuario()},
            {"Nombre:",  orEmpty(usuarioActual.getNombre())},
            {"Apellido:", orEmpty(usuarioActual.getApellido())},
            {"Email:",   orEmpty(usuarioActual.getEmail())},
            {"Telefono:", orEmpty(usuarioActual.getTelefono())},
            {"Rol:",     obtenerNombreRol(usuarioActual.getRol())},
            {"Estado:",  usuarioActual.isActivo() ? "Activo" : "Inactivo"}
        };

        for (int i = 0; i < campos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1;
            JLabel lbl = new JLabel(campos[i][0]);
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            lbl.setForeground(new Color(97, 97, 97));
            card.add(lbl, gbc);

            gbc.gridx = 1;
            JLabel val = new JLabel(campos[i][1]);
            val.setFont(new Font("Arial", Font.PLAIN, 13));
            val.setForeground(new Color(33, 33, 33));
            card.add(val, gbc);
        }

        outer.add(card);
        return outer;
    }

    private String orEmpty(String s) { return s != null ? s : ""; }


    // Metodo: cerrarSesion
    private void cerrarSesion() {
        if (Utils.showConfirm("Confirmar", "Desea cerrar sesion?")) {
            Sesion.cerrarSesion();
            mainFrame.setContentPane(new LoginPanel(mainFrame));
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }
}


