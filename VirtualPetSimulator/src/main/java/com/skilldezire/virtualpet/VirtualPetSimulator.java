package com.skilldezire.virtualpet;

import com.skilldezire.virtualpet.ui.GameFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Virtual Pet Simulator.
 *
 * <p>Initializes the Swing Look &amp; Feel and launches {@link GameFrame}
 * safely on the AWT Event Dispatch Thread (EDT).</p>
 */
public final class VirtualPetSimulator {

    private VirtualPetSimulator() {
        // Prevent instantiation of launcher class.
    }

    /**
     * Launches the Virtual Pet Simulator desktop application.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if unavailable.
        }
    }
}
