package com.skilldezire.virtualpet.ui;

import com.skilldezire.virtualpet.model.Pet;
import com.skilldezire.virtualpet.service.PetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Game-over screen displayed when the active pet reaches {@code RAN_AWAY}.
 *
 * <p>Summarizes the simulation outcome and provides an "Adopt New Pet" button
 * to restart with a fresh companion.</p>
 */
public class GameOverPanel extends JPanel {

    private static final Color BG_COLOR = new Color(244, 246, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(214, 221, 235);
    private static final Color DANGER_RED = new Color(185, 28, 28);
    private static final Color PRIMARY_ACCENT = new Color(79, 70, 229);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private final GameFrame gameFrame;
    private final PetManager petManager;

    private final JLabel titleLabel;
    private final JLabel reasonLabel;
    private final JTextArea farewellArtArea;
    private final JLabel summaryStatsLabel;

    /**
     * Builds the game-over panel linked to the parent frame and pet manager.
     *
     * @param gameFrame  parent frame handling navigation
     * @param petManager service providing session summary details
     */
    public GameOverPanel(GameFrame gameFrame, PetManager petManager) {
        this.gameFrame = gameFrame;
        this.petManager = petManager;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(36, 48, 36, 48)));

        JLabel badge = new JLabel("SIMULATION ENDED");
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(DANGER_RED);
        badge.setAlignmentX(CENTER_ALIGNMENT);

        this.titleLabel = new JLabel("Your Pet Ran Away", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        this.reasonLabel = new JLabel(" ", SwingConstants.CENTER);
        reasonLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        reasonLabel.setForeground(TEXT_MUTED);
        reasonLabel.setAlignmentX(CENTER_ALIGNMENT);

        this.farewellArtArea = new JTextArea(4, 32);
        farewellArtArea.setEditable(false);
        farewellArtArea.setFocusable(false);
        farewellArtArea.setFont(new Font("Monospaced", Font.BOLD, 15));
        farewellArtArea.setBackground(new Color(30, 41, 59));
        farewellArtArea.setForeground(new Color(226, 232, 240));
        farewellArtArea.setBorder(new EmptyBorder(16, 24, 16, 24));
        farewellArtArea.setAlignmentX(CENTER_ALIGNMENT);

        JPanel artBox = new JPanel(new BorderLayout());
        artBox.setBorder(new LineBorder(new Color(51, 65, 85), 1, true));
        artBox.add(farewellArtArea, BorderLayout.CENTER);
        artBox.setAlignmentX(CENTER_ALIGNMENT);

        this.summaryStatsLabel = new JLabel(" ", SwingConstants.CENTER);
        summaryStatsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        summaryStatsLabel.setForeground(TEXT_DARK);
        summaryStatsLabel.setAlignmentX(CENTER_ALIGNMENT);

        JButton adoptNewButton = new JButton("Adopt New Pet");
        adoptNewButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        adoptNewButton.setBackground(PRIMARY_ACCENT);
        adoptNewButton.setForeground(Color.WHITE);
        adoptNewButton.setFocusPainted(false);
        adoptNewButton.setBorder(new EmptyBorder(12, 28, 12, 28));
        adoptNewButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adoptNewButton.setAlignmentX(CENTER_ALIGNMENT);
        adoptNewButton.addActionListener(e -> gameFrame.returnToSelection());

        card.add(badge);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(reasonLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(artBox);
        card.add(Box.createVerticalStrut(20));
        card.add(summaryStatsLabel);
        card.add(Box.createVerticalStrut(24));
        card.add(adoptNewButton);

        add(card);
    }

    /**
     * Populates the summary labels and ASCII art from the ended session.
     */
    public void refreshSummary() {
        Pet pet = petManager.getActivePet();
        if (pet == null) {
            return;
        }
        titleLabel.setText(pet.getName() + " Has Run Away");
        reasonLabel.setText(petManager.getRunAwayReason() + "  " + pet.react());
        farewellArtArea.setText(pet.getAsciiArt());
        summaryStatsLabel.setText("Species: " + pet.getSpecies()
                + "   |   Ticks Survived: " + petManager.getTicksSurvived()
                + "   |   Care Actions: " + petManager.getTotalActions());
    }
}
