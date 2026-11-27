package com.kozzy;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.BookingController;
import com.kozzy.views.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Main: Titik masuk aplikasi Kozzy Desktop (Sinkron dengan Kozzy Web PHP).
 */
public class Main {
    public static void main(String[] args) {
        UITheme.setupFlatLaf();

        SwingUtilities.invokeLater(() -> {
            try {
                new BookingController().cekMasaSewa();
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Terjadi kesalahan saat memulai aplikasi:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
