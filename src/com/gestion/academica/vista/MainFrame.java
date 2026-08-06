package com.gestion.academica.vista;

import javax.swing.*;


// Clase MainFrame

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 700;

    // Constructor de la clase
    public MainFrame() {
        initializeFrame();
    }

    
    // Metodo: initializeFrame
    private void initializeFrame() {
        setTitle("Sistema de Gestion Academica Universitaria - Panel Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setResizable(true);
        createMenuBar();
        setContentPane(new LoginPanel(this));

        setVisible(true);
    }

    
    // Metodo: createMenuBar
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);
        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcerca = new JMenuItem("Acerca de");
        itemAcerca.addActionListener(e -> showAbout());
        menuAyuda.add(itemAcerca);

        menuBar.add(menuArchivo);
        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);
    }

    
    // Metodo: showAbout
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Sistema de Gestion Academica Universitaria\n" +
            "Version 1.0\n\n" +
            "Tecnologias: Java, Swing, JDBC y MySQL\n" +
            "Modulo: Gestion integral de estudiantes, profesores, cursos, matriculas y calificaciones.",
            "Acerca de",
            JOptionPane.INFORMATION_MESSAGE);
    }

    
    // Metodo: main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}



