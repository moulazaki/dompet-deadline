package com.dompetdeadline;

import com.dompetdeadline.repository.DatabaseManager;
import com.dompetdeadline.view.MainFrame;

import javax.swing.*;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            DatabaseManager.initDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menginisialisasi database SQLite:\n" + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
