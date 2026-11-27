package com.skilldezire.expensetracker;

import com.skilldezire.expensetracker.service.TransactionService;
import com.skilldezire.expensetracker.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the ExpenseTracker Java Swing desktop application.
 */
public final class ExpenseTracker {

    private ExpenseTracker() {
        // Entry point class; prevent instantiation.
    }

    /**
     * Launches the Swing user interface on the Event Dispatch Thread (EDT).
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if system L&F is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                TransactionService service = new TransactionService();
                MainFrame frame = new MainFrame(service);
                frame.setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to initialize ExpenseTracker:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
