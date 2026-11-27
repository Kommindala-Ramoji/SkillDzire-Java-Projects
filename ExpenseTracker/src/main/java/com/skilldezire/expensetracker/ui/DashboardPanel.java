package com.skilldezire.expensetracker.ui;

import com.skilldezire.expensetracker.model.Category;
import com.skilldezire.expensetracker.service.TransactionService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Dashboard view displaying summary metric cards (Total Income, Total Expenses,
 * Current Balance) and horizontal category breakdown bars for expenses.
 */
public class DashboardPanel extends JPanel {

    private final TransactionService service;

    private final JLabel incomeValueLabel;
    private final JLabel expenseValueLabel;
    private final JLabel balanceValueLabel;
    private final JLabel countSummaryLabel;
    private final JPanel breakdownListPanel;

    /**
     * Constructs the dashboard panel bound to the provided {@link TransactionService}.
     *
     * @param service transaction service
     */
    public DashboardPanel(TransactionService service) {
        this.service = service;

        setBackground(MainFrame.BACKGROUND_COLOR);
        setLayout(new BorderLayout(0, 20));

        // Top KPI summary cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 18, 0));
        kpiRow.setOpaque(false);

        incomeValueLabel = new JLabel("$0.00");
        expenseValueLabel = new JLabel("$0.00");
        balanceValueLabel = new JLabel("$0.00");

        kpiRow.add(buildMetricCard("Total Income", "All recorded inflows", incomeValueLabel, MainFrame.SUCCESS_COLOR));
        kpiRow.add(buildMetricCard("Total Expenses", "All recorded outflows", expenseValueLabel, MainFrame.DANGER_COLOR));
        kpiRow.add(buildMetricCard("Current Balance", "Net income minus expenses", balanceValueLabel, MainFrame.PRIMARY_COLOR));

        add(kpiRow, BorderLayout.NORTH);

        // Category breakdown card
        JPanel breakdownCard = MainFrame.createRoundedCard(14);
        breakdownCard.setLayout(new BorderLayout(0, 14));
        breakdownCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel breakdownHeader = new JPanel(new BorderLayout());
        breakdownHeader.setOpaque(false);

        JLabel sectionTitle = new JLabel("Expense Breakdown by Category");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(MainFrame.TEXT_PRIMARY);

        countSummaryLabel = new JLabel("0 transactions");
        countSummaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        countSummaryLabel.setForeground(MainFrame.TEXT_MUTED);

        breakdownHeader.add(sectionTitle, BorderLayout.WEST);
        breakdownHeader.add(countSummaryLabel, BorderLayout.EAST);

        breakdownListPanel = new JPanel();
        breakdownListPanel.setOpaque(false);
        breakdownListPanel.setLayout(new BoxLayout(breakdownListPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(breakdownListPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        breakdownCard.add(breakdownHeader, BorderLayout.NORTH);
        breakdownCard.add(scrollPane, BorderLayout.CENTER);

        add(breakdownCard, BorderLayout.CENTER);
    }

    private JPanel buildMetricCard(String title, String caption, JLabel valueLabel, Color accentColor) {
        JPanel card = MainFrame.createRoundedCard(14);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(MainFrame.TEXT_MUTED);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(12, 14));

        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(dot, BorderLayout.EAST);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        captionLabel.setForeground(MainFrame.TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(captionLabel, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Recomputes summary totals and rebuilds the category spending bars.
     */
    public void refreshData() {
        double totalIncome = service.getTotalIncome();
        double totalExpenses = service.getTotalExpenses();
        double balance = service.getBalance();

        incomeValueLabel.setText(MainFrame.formatCurrency(totalIncome));
        expenseValueLabel.setText(MainFrame.formatCurrency(totalExpenses));
        balanceValueLabel.setText(MainFrame.formatCurrency(balance));
        balanceValueLabel.setForeground(balance < 0 ? MainFrame.DANGER_COLOR : MainFrame.PRIMARY_COLOR);

        int txCount = service.getAllTransactions().size();
        countSummaryLabel.setText(txCount + (txCount == 1 ? " transaction total" : " transactions total"));

        breakdownListPanel.removeAll();
        Map<Category, Double> categoryTotals = service.getCategoryTotals();

        if (categoryTotals.isEmpty() || totalExpenses <= 0.0) {
            JLabel emptyLabel = new JLabel("No expenses recorded yet. Add an expense to see category proportions.");
            emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
            emptyLabel.setForeground(MainFrame.TEXT_MUTED);
            emptyLabel.setBorder(new EmptyBorder(24, 0, 24, 0));
            breakdownListPanel.add(emptyLabel);
        } else {
            List<Map.Entry<Category, Double>> entries = new ArrayList<>(categoryTotals.entrySet());
            entries.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

            for (Map.Entry<Category, Double> entry : entries) {
                breakdownListPanel.add(buildCategoryBarRow(entry.getKey(), entry.getValue(), totalExpenses));
                breakdownListPanel.add(Box.createVerticalStrut(12));
            }
        }

        breakdownListPanel.revalidate();
        breakdownListPanel.repaint();
    }

    private JPanel buildCategoryBarRow(Category category, double amount, double totalExpenses) {
        double ratio = totalExpenses > 0 ? Math.min(1.0, amount / totalExpenses) : 0.0;
        int percent = (int) Math.round(ratio * 100.0);

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);

        JLabel nameLabel = new JLabel(category.getDisplayName());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        nameLabel.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel statsLabel = new JLabel(MainFrame.formatCurrency(amount) + "  (" + percent + "%)");
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statsLabel.setForeground(MainFrame.TEXT_MUTED);

        labelRow.add(nameLabel, BorderLayout.WEST);
        labelRow.add(statsLabel, BorderLayout.EAST);

        JPanel barTrack = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(0xE2, 0xE8, 0xF0));
                g2.fillRoundRect(0, 0, w, h, h, h);

                int fillWidth = (int) Math.round(w * ratio);
                if (fillWidth > 0) {
                    g2.setColor(MainFrame.PRIMARY_COLOR);
                    g2.fillRoundRect(0, 0, Math.max(fillWidth, h), h, h, h);
                }
                g2.dispose();
            }
        };
        barTrack.setOpaque(false);
        barTrack.setPreferredSize(new Dimension(0, 10));
        barTrack.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        row.add(labelRow);
        row.add(Box.createVerticalStrut(6));
        row.add(barTrack);
        return row;
    }
}
