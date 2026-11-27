package com.skilldezire.expensetracker.ui;

import com.skilldezire.expensetracker.service.TransactionService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Primary application window implementing a modern flat UI layout with
 * sidebar navigation, a top header bar, and a {@link CardLayout} workspace.
 */
public class MainFrame extends JFrame {

    // Flat UI design tokens
    public static final Color PRIMARY_COLOR = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color SUCCESS_COLOR = new Color(0x16, 0xA3, 0x4A);
    public static final Color DANGER_COLOR = new Color(0xDC, 0x26, 0x26);
    public static final Color BACKGROUND_COLOR = new Color(0xF8, 0xFA, 0xFC);
    public static final Color CARD_COLOR = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    public static final Color SIDEBAR_BG = new Color(0x0F, 0x17, 0x2A);
    public static final Color SIDEBAR_HOVER = new Color(0x1E, 0x29, 0x3B);
    public static final Color SIDEBAR_MUTED = new Color(0x94, 0xA3, 0xB8);

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_ADD = "ADD_TRANSACTION";
    public static final String CARD_HISTORY = "HISTORY";

    private static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);

    private final TransactionService service;
    private final CardLayout cardLayout;
    private final JPanel contentCards;
    private final DashboardPanel dashboardPanel;
    private final TransactionPanel transactionPanel;
    private final HistoryPanel historyPanel;

    private final JLabel headerTitleLabel;
    private final JLabel headerSubtitleLabel;
    private final JLabel headerBalanceBadge;
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    /**
     * Constructs the main application window and initializes all views.
     *
     * @param service backing transaction service
     */
    public MainFrame(TransactionService service) {
        super("ExpenseTracker — Personal Finance Manager");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 660));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Right main area (header + card container)
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(BACKGROUND_COLOR);

        headerTitleLabel = new JLabel("Dashboard");
        headerTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        headerTitleLabel.setForeground(TEXT_PRIMARY);

        headerSubtitleLabel = new JLabel("Overview of your income, expenses, and spending categories");
        headerSubtitleLabel.setFont(FONT_REGULAR);
        headerSubtitleLabel.setForeground(TEXT_MUTED);

        headerBalanceBadge = new JLabel();
        headerBalanceBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
        headerBalanceBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        headerBalanceBadge.setOpaque(true);
        headerBalanceBadge.setBackground(new Color(0xEF, 0xF6, 0xFF));
        headerBalanceBadge.setForeground(PRIMARY_COLOR);

        rightContainer.add(buildHeaderBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(BACKGROUND_COLOR);
        contentCards.setBorder(new EmptyBorder(20, 24, 24, 24));

        dashboardPanel = new DashboardPanel(service);
        transactionPanel = new TransactionPanel(service, this::refreshAllViews);
        historyPanel = new HistoryPanel(service, this::refreshAllViews);

        contentCards.add(dashboardPanel, CARD_DASHBOARD);
        contentCards.add(transactionPanel, CARD_ADD);
        contentCards.add(historyPanel, CARD_HISTORY);

        rightContainer.add(contentCards, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);

        navigateTo(CARD_DASHBOARD);
        refreshAllViews();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brandTitle = new JLabel("ExpenseTracker");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel brandSub = new JLabel("Personal Finance");
        brandSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        brandSub.setForeground(SIDEBAR_MUTED);
        brandSub.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(brandTitle);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(brandSub);
        sidebar.add(Box.createVerticalStrut(28));

        JLabel navHeading = new JLabel("MENU");
        navHeading.setFont(new Font("SansSerif", Font.BOLD, 11));
        navHeading.setForeground(SIDEBAR_MUTED);
        navHeading.setBorder(new EmptyBorder(0, 12, 8, 0));
        navHeading.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(navHeading);

        addNavItem(sidebar, CARD_DASHBOARD, "Dashboard");
        sidebar.add(Box.createVerticalStrut(6));
        addNavItem(sidebar, CARD_ADD, "Add Transaction");
        sidebar.add(Box.createVerticalStrut(6));
        addNavItem(sidebar, CARD_HISTORY, "History");

        sidebar.add(Box.createVerticalGlue());

        JLabel footerLabel = new JLabel("<html><span style='color:#94A3B8'>Data stored locally in<br><b>data/transactions.csv</b></span></html>");
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footerLabel.setBorder(new EmptyBorder(12, 8, 0, 8));
        footerLabel.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(footerLabel);

        return sidebar;
    }

    private void addNavItem(JPanel sidebar, String cardKey, String label) {
        NavButton button = new NavButton(label);
        button.addActionListener(e -> navigateTo(cardKey));
        navButtons.put(cardKey, button);
        sidebar.add(button);
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(CARD_COLOR);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(16, 24, 16, 24)
        ));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(headerTitleLabel);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(headerSubtitleLabel);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightActions.setOpaque(false);

        JButton quickAddBtn = createFlatButton("+ New Entry", PRIMARY_COLOR, Color.WHITE);
        quickAddBtn.addActionListener(e -> navigateTo(CARD_ADD));

        rightActions.add(headerBalanceBadge);
        rightActions.add(quickAddBtn);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        return header;
    }

    /**
     * Switches the visible workspace card and updates sidebar/header highlights.
     *
     * @param cardKey target card identifier
     */
    public void navigateTo(String cardKey) {
        cardLayout.show(contentCards, cardKey);
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }

        if (CARD_DASHBOARD.equals(cardKey)) {
            headerTitleLabel.setText("Dashboard");
            headerSubtitleLabel.setText("Overview of your income, expenses, and category breakdown");
        } else if (CARD_ADD.equals(cardKey)) {
            headerTitleLabel.setText("Add Transaction");
            headerSubtitleLabel.setText("Record a new income or expense entry");
        } else if (CARD_HISTORY.equals(cardKey)) {
            headerTitleLabel.setText("Transaction History");
            headerSubtitleLabel.setText("Browse, filter by category, or remove existing entries");
        }
    }

    /**
     * Refreshes all panels and header indicators after data mutations.
     */
    public void refreshAllViews() {
        dashboardPanel.refreshData();
        historyPanel.refreshTable();

        double balance = service.getBalance();
        headerBalanceBadge.setText("Balance: " + formatCurrency(balance));
        if (balance < 0) {
            headerBalanceBadge.setBackground(new Color(0xFE, 0xE2, 0xE2));
            headerBalanceBadge.setForeground(DANGER_COLOR);
        } else {
            headerBalanceBadge.setBackground(new Color(0xEF, 0xF6, 0xFF));
            headerBalanceBadge.setForeground(PRIMARY_COLOR);
        }
    }

    /**
     * Formats a monetary value using US currency formatting.
     *
     * @param amount numeric value
     * @return formatted string such as {@code $1,234.56}
     */
    public static String formatCurrency(double amount) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
    }

    /**
     * Creates a white rounded card container with a subtle border.
     *
     * @param cornerRadius corner arc radius in pixels
     * @return styled {@link JPanel}
     */
    public static JPanel createRoundedCard(int cornerRadius) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_COLOR);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    /**
     * Creates a crisp custom-painted flat rounded button so colors render consistently across OS Look &amp; Feels.
     *
     * @param text       button caption
     * @param background fill color
     * @param foreground text color
     * @return styled {@link JButton}
     */
    public static JButton createFlatButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isRollover() ? background.darker() : background;
                if (!isEnabled()) {
                    fill = BORDER_COLOR;
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BOLD);
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
        return button;
    }

    /**
     * Custom sidebar navigation button with active highlight and hover state.
     */
    private static final class NavButton extends JButton {
        private boolean active;
        private boolean hovered;

        NavButton(String text) {
            super(text);
            setFont(FONT_BOLD);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 14, 11, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
            updateTextColor();
        }

        void setActive(boolean active) {
            this.active = active;
            updateTextColor();
            repaint();
        }

        private void updateTextColor() {
            setForeground(active ? Color.WHITE : SIDEBAR_MUTED);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(PRIMARY_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (hovered) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
