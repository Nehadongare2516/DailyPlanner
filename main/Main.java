package main;

import ui.PlannerFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Use system look and feel for a more native look
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            PlannerFrame frame = new PlannerFrame();
            frame.setVisible(true);
        });
    }
}

