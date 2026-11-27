package com.skilldezire.virtualpet.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Styled adoption screen allowing the user to pick a pet species (Dog, Cat,
 * or Bird) and enter a custom name before starting the simulation.
 */
public class PetSelectionPanel extends JPanel {

    private static final Color BG_COLOR = new Color(244, 246, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_SELECTED_BG = new Color(238, 242, 255);
    private static final Color BORDER_DEFAULT = new Color(214, 221, 235);
    private static final Color BORDER_SELECTED = new Color(79, 70, 229);
    private static final Color PRIMARY_ACCENT = new Color(79, 70, 229);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ERROR_RED = new Color(220, 38, 38);

    private final GameFrame gameFrame;
    private final Map<String, JToggleButton> speciesButtons = new LinkedHashMap<>();
    private final JTextField nameField;
    private final JLabel validationLabel;
    private String selectedSpecies = "Dog";

    /**
     * Builds the adoption panel attached to the parent {@link GameFrame}.
     *
     * @param gameFrame parent frame handling screen transitions
     */
    public PetSelectionPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout(0, 24));
        setBackground(BG_COLOR);
        setBorder(new EmptyBorder(36, 48, 36, 48));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSpeciesCards(), BorderLayout.CENTER);

        this.nameField = new JTextField(20);
        this.validationLabel = new JLabel(" ");
        add(buildBottomForm(), BorderLayout.SOUTH);

        updateCardStyles();
    }

    /**
     * Clears validation errors and resets inputs for a fresh adoption.
     */
    public void resetForm() {
        selectedSpecies = "Dog";
        JToggleButton dogButton = speciesButtons.get("Dog");
        if (dogButton != null) {
            dogButton.setSelected(true);
        }
        nameField.setText("");
        validationLabel.setText(" ");
        updateCardStyles();
        nameField.requestFocusInWindow();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Adopt Your Virtual Companion");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Pick a species, name your new friend, and keep their hunger, happiness, and energy balanced.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        return header;
    }

    private JPanel buildSpeciesCards() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 20, 0));
        grid.setOpaque(false);

        ButtonGroup group = new ButtonGroup();

        addSpeciesCard(grid, group, "Dog",
                "    / \\__\n   (    @\\___\n   /         O\n  /   (_____/\n /_____/   U",
                "Loyal & Playful",
                "Extra happiness boost from Fetch (+26), slightly brisker appetite.");

        addSpeciesCard(grid, group, "Cat",
                "    /\\_/\\\n   ( ^.^ )\n   /  w  \\ /\n  (       )\n   \"\"   \"\"",
                "Cozy & Independent",
                "Expert napper (+36 Energy) with gentle energy drain.");

        addSpeciesCard(grid, group, "Bird",
                "    \\  _  /\n     (o>o)\n   //(   )\\\\\n     ==\"==\n    -------",
                "Musical & Bright",
                "Cheerful songbird that gets an extra mood lift from seeds.");

        return grid;
    }

    private void addSpeciesCard(
            JPanel container,
            ButtonGroup group,
            String species,
            String previewArt,
            String tagline,
            String traitDescription) {

        JToggleButton card = new JToggleButton();
        card.setLayout(new BorderLayout(0, 10));
        card.setFocusPainted(false);
        card.setContentAreaFilled(true);
        card.setOpaque(true);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel speciesLabel = new JLabel(species, SwingConstants.CENTER);
        speciesLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        speciesLabel.setForeground(TEXT_DARK);

        JLabel artLabel = new JLabel(toHtmlPre(previewArt), SwingConstants.CENTER);
        artLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        artLabel.setForeground(new Color(51, 65, 85));

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);

        JLabel taglineLabel = new JLabel(tagline);
        taglineLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        taglineLabel.setForeground(PRIMARY_ACCENT);
        taglineLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><div style='text-align:center;width:185px;'>"
                + traitDescription + "</div></html>", SwingConstants.CENTER);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_MUTED);
        descLabel.setAlignmentX(CENTER_ALIGNMENT);

        footer.add(taglineLabel);
        footer.add(Box.createVerticalStrut(6));
        footer.add(descLabel);

        card.add(speciesLabel, BorderLayout.NORTH);
        card.add(artLabel, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        if ("Dog".equals(species)) {
            card.setSelected(true);
        }
        card.addActionListener(e -> {
            selectedSpecies = species;
            updateCardStyles();
        });

        group.add(card);
        speciesButtons.put(species, card);
        container.add(card);
    }

    private JPanel buildBottomForm() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(CARD_BG);
        wrapper.setBorder(new CompoundBorder(
                new LineBorder(BORDER_DEFAULT, 1, true),
                new EmptyBorder(20, 24, 18, 24)));

        JPanel row = new JPanel();
        row.setOpaque(false);

        JLabel promptLabel = new JLabel("Pet Name:");
        promptLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        promptLabel.setForeground(TEXT_DARK);

        nameField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        nameField.setPreferredSize(new Dimension(240, 38));
        nameField.setBorder(new CompoundBorder(
                new LineBorder(BORDER_DEFAULT, 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        JButton adoptButton = new JButton("Adopt Pet");
        adoptButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        adoptButton.setBackground(PRIMARY_ACCENT);
        adoptButton.setForeground(Color.WHITE);
        adoptButton.setFocusPainted(false);
        adoptButton.setBorder(new EmptyBorder(10, 24, 10, 24));
        adoptButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ActionListener submitAction = e -> handleAdoption();
        adoptButton.addActionListener(submitAction);
        nameField.addActionListener(submitAction);

        row.add(promptLabel);
        row.add(Box.createHorizontalStrut(10));
        row.add(nameField);
        row.add(Box.createHorizontalStrut(14));
        row.add(adoptButton);

        validationLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        validationLabel.setForeground(ERROR_RED);
        validationLabel.setAlignmentX(CENTER_ALIGNMENT);

        wrapper.add(row);
        wrapper.add(Box.createVerticalStrut(6));
        wrapper.add(validationLabel);
        return wrapper;
    }

    private void handleAdoption() {
        String rawName = nameField.getText().trim();
        if (rawName.isEmpty()) {
            validationLabel.setText("Please enter a name for your new pet.");
            nameField.requestFocusInWindow();
            return;
        }
        if (rawName.length() > 24) {
            validationLabel.setText("Name must be 24 characters or fewer.");
            nameField.requestFocusInWindow();
            return;
        }
        validationLabel.setText(" ");
        gameFrame.startAdoption(selectedSpecies, rawName);
    }

    private void updateCardStyles() {
        for (Map.Entry<String, JToggleButton> entry : speciesButtons.entrySet()) {
            boolean isSelected = entry.getKey().equals(selectedSpecies);
            JToggleButton card = entry.getValue();
            card.setBackground(isSelected ? CARD_SELECTED_BG : CARD_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(isSelected ? BORDER_SELECTED : BORDER_DEFAULT, isSelected ? 2 : 1, true),
                    new EmptyBorder(18, 16, 18, 16)));
        }
    }

    private String toHtmlPre(String ascii) {
        String escaped = ascii.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><pre style='margin:0;'>" + escaped + "</pre></html>";
    }
}
