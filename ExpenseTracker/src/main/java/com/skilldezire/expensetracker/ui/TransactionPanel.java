package com.skilldezire.expensetracker.ui;

import com.skilldezire.expensetracker.model.Category;
import com.skilldezire.expensetracker.model.Transaction;
import com.skilldezire.expensetracker.service.TransactionService;
import com.skilldezire.expensetracker.util.InputValidator;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

/**
 * Form panel allowing users to validate and record new income or expense transactions.
 */
public class TransactionPanel extends JPanel {

    private final TransactionService service;
    private final Runnable onTransactionAdded;

    private final JRadioButton expenseRadio;
    private final JRadioButton incomeRadio;
    private final JComboBox<Category> categoryCombo;
    private final JTextField amountField;
    private final JTextField dateField;
    private final JTextField descriptionField;
    private final JLabel feedbackLabel;
    private JButton submitButton;

    /**
     * Constructs the transaction entry form.
     *
     * @param service            transaction service
     * @param onTransactionAdded callback invoked after a transaction is saved
     */
    public TransactionPanel(TransactionService service, Runnable onTransactionAdded) {
        this.service = service;
        this.onTransactionAdded = onTransactionAdded;

        setBackground(MainFrame.BACKGROUND_COLOR);
        setLayout(new GridBagLayout());

        JPanel formCard = MainFrame.createRoundedCard(14);
        formCard.setLayout(new BorderLayout(0, 18));
        formCard.setBorder(new EmptyBorder(26, 30, 26, 30));
        formCard.setPreferredSize(new Dimension(560, 470));

        // Card header
        JPanel titlePanel = new JPanel(new BorderLayout(0, 4));
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("New Financial Entry");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(MainFrame.TEXT_PRIMARY);
        JLabel subtitleLabel = new JLabel("All fields are validated before saving to local storage.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(MainFrame.TEXT_MUTED);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        formCard.add(titlePanel, BorderLayout.NORTH);

        // Form inputs
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);

        expenseRadio = new JRadioButton("Expense", true);
        incomeRadio = new JRadioButton("Income");
        styleTypeRadio(expenseRadio, MainFrame.DANGER_COLOR);
        styleTypeRadio(incomeRadio, MainFrame.SUCCESS_COLOR);

        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(expenseRadio);
        typeGroup.add(incomeRadio);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        typePanel.setOpaque(false);
        typePanel.add(expenseRadio);
        typePanel.add(incomeRadio);

        categoryCombo = new JComboBox<>(Category.values());
        categoryCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setPreferredSize(new Dimension(0, 36));

        amountField = createStyledTextField();
        dateField = createStyledTextField();
        dateField.setText(LocalDate.now().toString());
        descriptionField = createStyledTextField();

        addFormRow(fieldsPanel, 0, "Transaction Type", typePanel);
        addFormRow(fieldsPanel, 1, "Category", categoryCombo);
        addFormRow(fieldsPanel, 2, "Amount ($)", amountField);
        addFormRow(fieldsPanel, 3, "Date (YYYY-MM-DD)", dateField);
        addFormRow(fieldsPanel, 4, "Description", descriptionField);

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        GridBagConstraints fbGbc = new GridBagConstraints();
        fbGbc.gridx = 0;
        fbGbc.gridy = 5;
        fbGbc.gridwidth = 2;
        fbGbc.anchor = GridBagConstraints.WEST;
        fbGbc.insets = new Insets(10, 0, 0, 0);
        fieldsPanel.add(feedbackLabel, fbGbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Action buttons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        JButton clearButton = MainFrame.createFlatButton("Clear", MainFrame.BORDER_COLOR, MainFrame.TEXT_PRIMARY);
        clearButton.addActionListener(e -> resetForm());

        submitButton = MainFrame.createFlatButton("Save Expense", MainFrame.PRIMARY_COLOR, Color.WHITE);
        submitButton.addActionListener(e -> handleSubmit());

        actionsPanel.add(clearButton);
        actionsPanel.add(submitButton);
        formCard.add(actionsPanel, BorderLayout.SOUTH);

        expenseRadio.addActionListener(e -> onTypeChanged(Transaction.Type.EXPENSE));
        incomeRadio.addActionListener(e -> onTypeChanged(Transaction.Type.INCOME));
        onTypeChanged(Transaction.Type.EXPENSE);

        add(formCard);
    }

    private void onTypeChanged(Transaction.Type type) {
        if (type == Transaction.Type.INCOME) {
            categoryCombo.setSelectedItem(Category.SALARY);
            submitButton.setText("Save Income");
        } else {
            if (categoryCombo.getSelectedItem() == Category.SALARY) {
                categoryCombo.setSelectedItem(Category.FOOD);
            }
            submitButton.setText("Save Expense");
        }
    }

    private void handleSubmit() {
        try {
            Category category = (Category) categoryCombo.getSelectedItem();
            double amount = InputValidator.parseValidAmount(amountField.getText());
            LocalDate date = InputValidator.parseValidDate(dateField.getText());
            String description = InputValidator.validateDescription(descriptionField.getText());

            Transaction saved;
            if (incomeRadio.isSelected()) {
                saved = service.addIncome(category, amount, date, description);
            } else {
                saved = service.addExpense(category, amount, date, description);
            }

            resetForm();
            showFeedback("Saved " + saved.getType().getDisplayName().toLowerCase()
                    + " of " + MainFrame.formatCurrency(saved.getAmount()) + ".", true);

            if (onTransactionAdded != null) {
                onTransactionAdded.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showFeedback(ex.getMessage(), false);
        }
    }

    private void resetForm() {
        amountField.setText("");
        descriptionField.setText("");
        dateField.setText(LocalDate.now().toString());
        feedbackLabel.setText(" ");
        amountField.requestFocusInWindow();
    }

    private void showFeedback(String message, boolean success) {
        feedbackLabel.setForeground(success ? MainFrame.SUCCESS_COLOR : MainFrame.DANGER_COLOR);
        feedbackLabel.setText(message);
    }

    private static void styleTypeRadio(JRadioButton radio, Color accent) {
        radio.setOpaque(false);
        radio.setFont(new Font("SansSerif", Font.BOLD, 13));
        radio.setForeground(accent);
        radio.setFocusPainted(false);
    }

    private static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(MainFrame.TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(0, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private static void addFormRow(JPanel panel, int row, String labelText, java.awt.Component component) {
        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = row;
        labelGbc.anchor = GridBagConstraints.WEST;
        labelGbc.insets = new Insets(8, 0, 8, 16);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(MainFrame.TEXT_PRIMARY);
        panel.add(label, labelGbc);

        GridBagConstraints fieldGbc = new GridBagConstraints();
        fieldGbc.gridx = 1;
        fieldGbc.gridy = row;
        fieldGbc.weightx = 1.0;
        fieldGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldGbc.insets = new Insets(8, 0, 8, 0);
        panel.add(component, fieldGbc);
    }
}
