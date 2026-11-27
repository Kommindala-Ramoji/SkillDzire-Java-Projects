package com.skilldezire.virtualpet.ui;

import com.skilldezire.virtualpet.model.Pet;
import com.skilldezire.virtualpet.model.PetState;
import com.skilldezire.virtualpet.service.PetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;

/**
 * Primary gameplay screen displaying the active pet's ASCII art, vital bars,
 * care controls, real-time decay timer, and timestamped activity log.
 */
public class GamePanel extends JPanel {

    private static final int TICK_INTERVAL_MS = 2500;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final Color BG_COLOR = new Color(244, 246, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(214, 221, 235);
    private static final Color VIEWPORT_BG = new Color(30, 41, 59);
    private static final Color VIEWPORT_FG = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Color HUNGER_RED = new Color(220, 53, 69);
    private static final Color HAPPINESS_AMBER = new Color(245, 158, 11);
    private static final Color ENERGY_BLUE = new Color(37, 99, 235);

    private final GameFrame gameFrame;
    private final PetManager petManager;
    private final Timer decayTimer;

    private final JLabel petTitleLabel;
    private final JLabel stateBadgeLabel;
    private final JLabel statsCounterLabel;

    private final JTextArea asciiArea;
    private final JTextArea reactionArea;

    private final JProgressBar hungerBar;
    private final JProgressBar happinessBar;
    private final JProgressBar energyBar;

    private final JButton feedButton;
    private final JButton playButton;
    private final JButton restButton;

    private final JTextArea activityLogArea;
    private PetState lastLoggedState;

    /**
     * Constructs the gameplay panel wired to the shared {@link PetManager}.
     *
     * @param gameFrame  parent frame handling navigation
     * @param petManager service managing pet lifecycle
     */
    public GamePanel(GameFrame gameFrame, PetManager petManager) {
        this.gameFrame = gameFrame;
        this.petManager = petManager;

        setLayout(new BorderLayout(18, 18));
        setBackground(BG_COLOR);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        this.petTitleLabel = new JLabel("Companion");
        this.stateBadgeLabel = new JLabel("NEUTRAL", SwingConstants.CENTER);
        this.statsCounterLabel = new JLabel("Ticks: 0  |  Actions: 0");

        this.asciiArea = new JTextArea(9, 28);
        this.reactionArea = new JTextArea(3, 28);

        this.hungerBar = createVitalBar(HUNGER_RED);
        this.happinessBar = createVitalBar(HAPPINESS_AMBER);
        this.energyBar = createVitalBar(ENERGY_BLUE);

        this.feedButton = createActionButton("Feed", new Color(220, 53, 69));
        this.playButton = createActionButton("Play", new Color(217, 119, 6));
        this.restButton = createActionButton("Rest", new Color(37, 99, 235));

        this.activityLogArea = new JTextArea(8, 30);

        add(buildHeaderBar(), BorderLayout.NORTH);
        add(buildCenterContent(), BorderLayout.CENTER);

        this.decayTimer = new Timer(TICK_INTERVAL_MS, e -> handleTick());
        wireActions();
    }

    /**
     * Initializes UI components and starts the auto-decay {@link Timer}
     * for a newly adopted pet.
     */
    public void startSession() {
        Pet pet = petManager.getActivePet();
        if (pet == null) {
            return;
        }
        activityLogArea.setText("");
        lastLoggedState = pet.getState();
        setControlsEnabled(true);
        appendLog("Adopted " + pet.getName() + " the " + pet.getSpecies() + "! Take good care of them.");
        refreshDisplay();
        decayTimer.restart();
    }

    /**
     * Halts the simulation auto-decay timer if running.
     */
    public void stopTimer() {
        if (decayTimer.isRunning()) {
            decayTimer.stop();
        }
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(CARD_BG);
        header.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 20, 14, 20)));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        petTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        petTitleLabel.setForeground(TEXT_DARK);

        statsCounterLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statsCounterLabel.setForeground(TEXT_MUTED);

        left.add(petTitleLabel);
        left.add(Box.createVerticalStrut(3));
        left.add(statsCounterLabel);

        stateBadgeLabel.setOpaque(true);
        stateBadgeLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        stateBadgeLabel.setPreferredSize(new Dimension(130, 34));
        stateBadgeLabel.setBorder(new EmptyBorder(6, 14, 6, 14));

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.add(stateBadgeLabel);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenterContent() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.46;
        gbc.insets = new Insets(0, 0, 0, 16);
        grid.add(buildPetStageCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.54;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(buildControlsAndLogPanel(), gbc);

        return grid;
    }

    private JPanel buildPetStageCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 18, 18, 18)));

        JLabel stageTitle = new JLabel("Habitat View");
        stageTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        stageTitle.setForeground(TEXT_DARK);

        asciiArea.setEditable(false);
        asciiArea.setFocusable(false);
        asciiArea.setBackground(VIEWPORT_BG);
        asciiArea.setForeground(VIEWPORT_FG);
        asciiArea.setFont(new Font("Monospaced", Font.BOLD, 16));
        asciiArea.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel viewportWrapper = new JPanel(new BorderLayout());
        viewportWrapper.setBackground(VIEWPORT_BG);
        viewportWrapper.setBorder(new LineBorder(new Color(51, 65, 85), 2, true));
        viewportWrapper.add(asciiArea, BorderLayout.CENTER);

        reactionArea.setEditable(false);
        reactionArea.setFocusable(false);
        reactionArea.setLineWrap(true);
        reactionArea.setWrapStyleWord(true);
        reactionArea.setBackground(new Color(248, 250, 252));
        reactionArea.setForeground(TEXT_DARK);
        reactionArea.setFont(new Font("SansSerif", Font.ITALIC, 14));
        reactionArea.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        card.add(stageTitle, BorderLayout.NORTH);
        card.add(viewportWrapper, BorderLayout.CENTER);
        card.add(reactionArea, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildControlsAndLogPanel() {
        JPanel column = new JPanel(new BorderLayout(0, 16));
        column.setOpaque(false);

        column.add(buildVitalsAndButtonsCard(), BorderLayout.NORTH);
        column.add(buildActivityLogCard(), BorderLayout.CENTER);
        return column;
    }

    private JPanel buildVitalsAndButtonsCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 20, 18, 20)));

        JLabel vitalsTitle = new JLabel("Vital Status");
        vitalsTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        vitalsTitle.setForeground(TEXT_DARK);
        vitalsTitle.setAlignmentX(LEFT_ALIGNMENT);

        card.add(vitalsTitle);
        card.add(Box.createVerticalStrut(12));
        card.add(createBarRow("Hunger (lower is better)", hungerBar));
        card.add(Box.createVerticalStrut(10));
        card.add(createBarRow("Happiness", happinessBar));
        card.add(Box.createVerticalStrut(10));
        card.add(createBarRow("Energy", energyBar));
        card.add(Box.createVerticalStrut(18));

        JPanel buttonRow = new JPanel(new GridLayout(1, 3, 12, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        buttonRow.add(feedButton);
        buttonRow.add(playButton);
        buttonRow.add(restButton);

        card.add(buttonRow);
        return card;
    }

    private JPanel createBarRow(String labelText, JProgressBar bar) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_MUTED);

        row.add(label, BorderLayout.NORTH);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildActivityLogCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        logTitle.setForeground(TEXT_DARK);

        activityLogArea.setEditable(false);
        activityLogArea.setLineWrap(true);
        activityLogArea.setWrapStyleWord(true);
        activityLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        activityLogArea.setBackground(new Color(248, 250, 252));
        activityLogArea.setForeground(TEXT_DARK);
        activityLogArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(activityLogArea);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        card.add(logTitle, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void wireActions() {
        feedButton.addActionListener(e -> performCareAction(petManager.feedPet()));
        playButton.addActionListener(e -> performCareAction(petManager.playWithPet()));
        restButton.addActionListener(e -> performCareAction(petManager.restPet()));
    }

    private void performCareAction(String outcomeMessage) {
        appendLog(outcomeMessage);
        refreshDisplay();
        checkStateChangeAndGameOver();
    }

    private void handleTick() {
        if (petManager.getActivePet() == null) {
            return;
        }
        petManager.advanceTick();
        refreshDisplay();
        checkStateChangeAndGameOver();
    }

    private void checkStateChangeAndGameOver() {
        Pet pet = petManager.getActivePet();
        if (pet == null) {
            return;
        }
        PetState current = pet.getState();
        if (current != lastLoggedState) {
            lastLoggedState = current;
            if (current == PetState.HUNGRY || current == PetState.TIRED || current == PetState.SAD) {
                appendLog("Alert: " + pet.getName() + " is now " + current.getDisplayName()
                        + " — " + current.getDescription());
            } else if (current == PetState.HAPPY) {
                appendLog(pet.getName() + " is feeling Happy!");
            }
        }
        if (petManager.isGameOver()) {
            setControlsEnabled(false);
            appendLog(pet.getName() + " ran away!");
            gameFrame.showGameOver();
        }
    }

    private void refreshDisplay() {
        Pet pet = petManager.getActivePet();
        if (pet == null) {
            return;
        }
        petTitleLabel.setText(pet.getName() + " (" + pet.getSpecies() + ")");
        statsCounterLabel.setText("Ticks Survived: " + petManager.getTicksSurvived()
                + "   |   Care Actions: " + petManager.getTotalActions());

        asciiArea.setText("\n" + pet.getAsciiArt());
        reactionArea.setText("\"" + pet.react() + "\"");

        updateBar(hungerBar, pet.getHunger(), "Hunger: " + pet.getHunger() + " / 100");
        updateBar(happinessBar, pet.getHappiness(), "Happiness: " + pet.getHappiness() + " / 100");
        updateBar(energyBar, pet.getEnergy(), "Energy: " + pet.getEnergy() + " / 100");

        applyStateBadge(pet.getState());
    }

    private void updateBar(JProgressBar bar, int value, String label) {
        bar.setValue(value);
        bar.setString(label);
    }

    private void applyStateBadge(PetState state) {
        stateBadgeLabel.setText(state.getDisplayName().toUpperCase());
        switch (state) {
            case HAPPY:
                stateBadgeLabel.setBackground(new Color(220, 252, 231));
                stateBadgeLabel.setForeground(new Color(22, 101, 52));
                break;
            case HUNGRY:
                stateBadgeLabel.setBackground(new Color(254, 226, 226));
                stateBadgeLabel.setForeground(new Color(153, 27, 27));
                break;
            case TIRED:
                stateBadgeLabel.setBackground(new Color(219, 234, 254));
                stateBadgeLabel.setForeground(new Color(30, 64, 175));
                break;
            case SAD:
                stateBadgeLabel.setBackground(new Color(254, 243, 199));
                stateBadgeLabel.setForeground(new Color(146, 64, 14));
                break;
            case RAN_AWAY:
                stateBadgeLabel.setBackground(new Color(226, 232, 240));
                stateBadgeLabel.setForeground(new Color(71, 85, 105));
                break;
            case NEUTRAL:
            default:
                stateBadgeLabel.setBackground(new Color(241, 245, 249));
                stateBadgeLabel.setForeground(TEXT_DARK);
                break;
        }
    }

    private void setControlsEnabled(boolean enabled) {
        feedButton.setEnabled(enabled);
        playButton.setEnabled(enabled);
        restButton.setEnabled(enabled);
    }

    private void appendLog(String message) {
        String timestamp = LocalTime.now().format(TIME_FMT);
        activityLogArea.append("[" + timestamp + "] " + message + "\n");
        activityLogArea.setCaretPosition(activityLogArea.getDocument().getLength());
    }

    private JProgressBar createVitalBar(Color fillColor) {
        JProgressBar bar = new JProgressBar(Pet.MIN_STAT, Pet.MAX_STAT);
        bar.setStringPainted(true);
        bar.setPreferredSize(new Dimension(280, 26));
        bar.setFont(new Font("SansSerif", Font.BOLD, 12));
        bar.setBackground(new Color(226, 232, 240));
        bar.setForeground(fillColor);
        bar.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        bar.setUI(new ColoredProgressBarUI(fillColor));
        return bar;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Custom ProgressBarUI guaranteeing consistent solid bar coloring across platforms.
     */
    private static class ColoredProgressBarUI extends BasicProgressBarUI {

        private final Color fillColor;

        ColoredProgressBarUI(Color fillColor) {
            this.fillColor = fillColor;
        }

        @Override
        protected void paintDeterminate(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = c.getWidth();
            int height = c.getHeight();
            g2.setColor(progressBar.getBackground());
            g2.fillRect(0, 0, width, height);

            int fillWidth = (int) Math.round(width * progressBar.getPercentComplete());
            if (fillWidth > 0) {
                g2.setColor(fillColor);
                g2.fillRect(0, 0, fillWidth, height);
            }

            if (progressBar.isStringPainted()) {
                paintString(g2, 0, 0, width, height, fillWidth, c.getInsets());
            }
            g2.dispose();
        }

        @Override
        protected Color getSelectionForeground() {
            return Color.WHITE;
        }

        @Override
        protected Color getSelectionBackground() {
            return TEXT_DARK;
        }
    }
}
