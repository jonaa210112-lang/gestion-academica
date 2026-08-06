package com.gestion.academica.util;

import javax.swing.*;


// Clase Utils

public class Utils {

    
    // Metodo: showError
    public static void showError(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }

    
    // Metodo: showInfo
    public static void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    
    // Metodo: showConfirm
    public static boolean showConfirm(String title, String message) {
        int result = JOptionPane.showConfirmDialog(null, message, title, JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }

    // Metodo: isEmpty
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
}



