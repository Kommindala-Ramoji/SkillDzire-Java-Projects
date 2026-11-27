package com.skilldezire.expensetracker.ui;

import com.skilldezire.expensetracker.model.Category;
import com.skilldezire.expensetracker.model.Transaction;
import com.skilldezire.expensetracker.service.TransactionService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/**
 * Displays the transaction ledger inside a styled {@link JTable} with
 * category filtering and row deletion.
 */
public class HistoryPanel extends JPanel {

    private static final String[] COLUMNS = {"ID", "Date", "Type", "Category", "Description", "Amount"};

    private final TransactionService service;
    private final Runnable onTransactionChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<Object> categoryFilterCombo;
    private final JLabel recordCountLabel;

    /**
     * Constructs the history table panel.
     *
     * @param service              transaction service
     * @param onTransactionChanged callback invoked after deleting a transaction
     */
    public HistoryPanel(TransactionService service, Runnable onTransactionChanged) {
        this.service = service;
        this.onTransactionChanged = onTransactionChanged;

        setBackground(MainFrame.BACKGROUND_COLOR);
        setLayout(new BorderLayout());

        JPanel card = MainFrame.createRoundedCard(14);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        // Top filter & action bar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftFilter.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter by Category:");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        filterLabel.setForeground(MainFrame.TEXT_PRIMARY);

        categoryFilterCombo = new JComboBox<>();
        categoryFilterCombo.addItem("All Categories");
        for (Category category : Category.values()) {
            categoryFilterCombo.addItem(category);
        }
        categoryFilterCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        categoryFilterCombo.setBackground(Color.WHITE);
        categoryFilterCombo.setPreferredSize(new Dimension(190, 34));
        categoryFilterCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof Category ? ((Category) value).getDisplayName() : String.valueOf(value));
                return this;
            }
        });
        categoryFilterCombo.addActionListener(e -> refreshTable());

        recordCountLabel = new JLabel("0 records");
        recordCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        recordCountLabel.setForeground(MainFrame.TEXT_MUTED);

        leftFilter.add(filterLabel);
        leftFilter.add(categoryFilterCombo);
        leftFilter.add(recordCountLabel);

        JButton deleteButton = MainFrame.createFlatButton("Delete Selected", MainFrame.DANGER_COLOR, Color.WHITE);
        deleteButton.addActionListener(e -> handleDeleteSelected());

        toolbar.add(leftFilter, BorderLayout.WEST);
        toolbar.add(deleteButton, BorderLayout.EAST);

        // Table configuration
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setGridColor(MainFrame.BORDER_COLOR);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(0xEF, 0xF6, 0xFF));
        table.setSelectionForeground(MainFrame.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(MainFrame.BACKGROUND_COLOR);
        header.setForeground(MainFrame.TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER_COLOR));
        header.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(105);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(155);
        table.getColumnModel().getColumn(4).setPreferredWidth(260);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);

        table.setDefaultRenderer(Object.class, new TransactionCellRenderer());
    }

    /**
     * Reloads table rows based on the currently selected category filter.
     */
    public void refreshTable() {
        Object selected = categoryFilterCombo.getSelectedItem();
        Category filter = selected instanceof Category ? (Category) selected : null;
        List<Transaction> rows = service.filterByCategory(filter);

        tableModel.setRowCount(0);
        for (Transaction tx : rows) {
            String signedAmount = (tx.getType() == Transaction.Type.INCOME ? "+" : "-")
                    + MainFrame.formatCurrency(tx.getAmount());
            tableModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getDate().toString(),
                    tx.getType().getDisplayName(),
                    tx.getCategory().getDisplayName(),
                    tx.getDescription(),
                    signedAmount
            });
        }

        recordCountLabel.setText(rows.size() + (rows.size() == 1 ? " record" : " records"));
    }

    private void handleDeleteSelected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a transaction row to delete.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        String description = String.valueOf(tableModel.getValueAt(selectedRow, 4));
        String amount = String.valueOf(tableModel.getValueAt(selectedRow, 5));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete transaction \"" + description + "\" (" + amount + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION && service.deleteTransaction(id)) {
            if (onTransactionChanged != null) {
                onTransactionChanged.run();
            } else {
                refreshTable();
            }
        }
    }

    /**
     * Custom cell renderer applying subtle zebra striping, padding, and semantic
     * colors for Income (#16A34A) and Expense (#DC2626) values.
     */
    private static final class TransactionCellRenderer extends DefaultTableCellRenderer {
        private static final Color STRIPE_BG = new Color(0xF8, 0xFA, 0xFC);

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));

            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : STRIPE_BG);
            }

            setForeground(MainFrame.TEXT_PRIMARY);
            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setHorizontalAlignment(SwingConstants.LEFT);

            if (column == 0) {
                setForeground(MainFrame.TEXT_MUTED);
                setFont(new Font("Monospaced", Font.PLAIN, 12));
            } else if (column == 2) {
                boolean isIncome = "Income".equals(String.valueOf(value));
                setForeground(isIncome ? MainFrame.SUCCESS_COLOR : MainFrame.DANGER_COLOR);
                setFont(new Font("SansSerif", Font.BOLD, 12));
            } else if (column == 5) {
                boolean isIncome = String.valueOf(value).startsWith("+");
                setForeground(isIncome ? MainFrame.SUCCESS_COLOR : MainFrame.DANGER_COLOR);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                setHorizontalAlignment(SwingConstants.RIGHT);
            }
            return this;
        }
    }
}
