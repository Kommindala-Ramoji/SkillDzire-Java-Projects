package com.skilldezire.virtualpet.ui;

import com.skilldezire.virtualpet.service.PetManager;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Main application window managing screen navigation via {@link CardLayout}.
 *
 * <p>Coordinates transitions between the adoption screen
 * ({@link PetSelectionPanel}), the live simulation screen ({@link GamePanel}),
 * and the farewell summary screen ({@link GameOverPanel}).</p>
 */
public class GameFrame extends JFrame {

    private static final String CARD_SELECTION = "SELECTION";
    private static final String CARD_GAME = "GAME";
    private static final String CARD_GAME_OVER = "GAME_OVER";

    private final PetManager petManager;
    private final CardLayout cardLayout;
    private final JPanel cardContainer;

    private final PetSelectionPanel selectionPanel;
    private final GamePanel gamePanel;
    private final GameOverPanel gameOverPanel;

    /**
     * Constructs and initializes the main simulator window and all screen cards.
     */
    public GameFrame() {
        super("Virtual Pet Simulator");
        this.petManager = new PetManager();
        this.cardLayout = new CardLayout();
        this.cardContainer = new JPanel(cardLayout);

        this.selectionPanel = new PetSelectionPanel(this);
        this.gamePanel = new GamePanel(this, petManager);
        this.gameOverPanel = new GameOverPanel(this, petManager);

        cardContainer.add(selectionPanel, CARD_SELECTION);
        cardContainer.add(gamePanel, CARD_GAME);
        cardContainer.add(gameOverPanel, CARD_GAME_OVER);

        setContentPane(cardContainer);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620));
        setPreferredSize(new Dimension(960, 660));
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gamePanel.stopTimer();
            }
        });

        cardLayout.show(cardContainer, CARD_SELECTION);
    }

    /**
     * Adopts the chosen pet and switches to the active gameplay screen.
     *
     * @param species selected pet species
     * @param petName validated pet name
     */
    public void startAdoption(String species, String petName) {
        petManager.adoptPet(species, petName);
        gamePanel.startSession();
        cardLayout.show(cardContainer, CARD_GAME);
    }

    /**
     * Stops simulation updates and displays the game-over summary screen.
     */
    public void showGameOver() {
        gamePanel.stopTimer();
        gameOverPanel.refreshSummary();
        cardLayout.show(cardContainer, CARD_GAME_OVER);
    }

    /**
     * Resets the session and returns to the pet adoption screen.
     */
    public void returnToSelection() {
        gamePanel.stopTimer();
        petManager.reset();
        selectionPanel.resetForm();
        cardLayout.show(cardContainer, CARD_SELECTION);
    }
}
