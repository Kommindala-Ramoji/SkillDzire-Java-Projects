package com.skilldezire.expensetracker.service;

import com.skilldezire.expensetracker.model.Category;
import com.skilldezire.expensetracker.model.Transaction;
import com.skilldezire.expensetracker.util.FileHandler;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Coordinates transaction lifecycle, financial aggregations, category filtering,
 * and automatic persistence via {@link FileHandler}.
 */
public class TransactionService {

    private final FileHandler fileHandler;
    private final List<Transaction> transactions;

    /**
     * Creates a service backed by the default CSV storage location and loads existing records.
     */
    public TransactionService() {
        this(new FileHandler());
    }

    /**
     * Creates a service backed by the supplied {@link FileHandler}.
     *
     * @param fileHandler persistence handler
     */
    public TransactionService(FileHandler fileHandler) {
        if (fileHandler == null) {
            throw new IllegalArgumentException("FileHandler must not be null.");
        }
        this.fileHandler = fileHandler;
        this.transactions = new ArrayList<>();
        loadFromStorage();
    }

    private void loadFromStorage() {
        try {
            transactions.clear();
            transactions.addAll(fileHandler.loadTransactions());
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load transactions from disk: " + ex.getMessage(), ex);
        }
    }

    private void persist() {
        try {
            fileHandler.saveTransactions(transactions);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save transactions to disk: " + ex.getMessage(), ex);
        }
    }

    /**
     * Records a new income transaction dated today.
     *
     * @param category    income category
     * @param amount      positive amount
     * @param description summary text
     * @return created {@link Transaction}
     */
    public Transaction addIncome(Category category, double amount, String description) {
        return addIncome(category, amount, LocalDate.now(), description);
    }

    /**
     * Records a new income transaction with an explicit date.
     *
     * @param category    income category
     * @param amount      positive amount
     * @param date        transaction date
     * @param description summary text
     * @return created {@link Transaction}
     */
    public Transaction addIncome(Category category, double amount, LocalDate date, String description) {
        Transaction tx = new Transaction(Transaction.Type.INCOME, category, amount, date, description);
        transactions.add(tx);
        persist();
        return tx;
    }

    /**
     * Records a new expense transaction dated today.
     *
     * @param category    expense category
     * @param amount      positive amount
     * @param description summary text
     * @return created {@link Transaction}
     */
    public Transaction addExpense(Category category, double amount, String description) {
        return addExpense(category, amount, LocalDate.now(), description);
    }

    /**
     * Records a new expense transaction with an explicit date.
     *
     * @param category    expense category
     * @param amount      positive amount
     * @param date        transaction date
     * @param description summary text
     * @return created {@link Transaction}
     */
    public Transaction addExpense(Category category, double amount, LocalDate date, String description) {
        Transaction tx = new Transaction(Transaction.Type.EXPENSE, category, amount, date, description);
        transactions.add(tx);
        persist();
        return tx;
    }

    /**
     * Deletes a transaction matching the supplied ID.
     *
     * @param id unique transaction ID
     * @return {@code true} if a record was removed, {@code false} otherwise
     */
    public boolean deleteTransaction(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        boolean removed = transactions.removeIf(tx -> tx.getId().equals(id.trim()));
        if (removed) {
            persist();
        }
        return removed;
    }

    /**
     * Returns all transactions sorted from newest date to oldest.
     *
     * @return unmodifiable list of transactions
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> sorted = new ArrayList<>(transactions);
        sorted.sort(Comparator.comparing(Transaction::getDate).reversed());
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Calculates the sum of all recorded income transactions.
     *
     * @return total income
     */
    public double getTotalIncome() {
        return sumByType(Transaction.Type.INCOME);
    }

    /**
     * Calculates the sum of all recorded expense transactions.
     *
     * @return total expenses
     */
    public double getTotalExpenses() {
        return sumByType(Transaction.Type.EXPENSE);
    }

    /**
     * Calculates net balance as {@code getTotalIncome() - getTotalExpenses()}.
     *
     * @return current balance
     */
    public double getBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    /**
     * Filters transactions by category, sorted newest-first.
     * Passing {@code null} returns all transactions.
     *
     * @param category target category or {@code null} for all
     * @return unmodifiable filtered list
     */
    public List<Transaction> filterByCategory(Category category) {
        if (category == null) {
            return getAllTransactions();
        }
        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : getAllTransactions()) {
            if (tx.getCategory() == category) {
                filtered.add(tx);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    /**
     * Aggregates total spending (expenses) grouped by {@link Category}.
     * Categories with no expenses are omitted.
     *
     * @return ordered map of category to expense total
     */
    public Map<Category, Double> getCategoryTotals() {
        return getCategoryTotals(Transaction.Type.EXPENSE);
    }

    /**
     * Aggregates total amounts grouped by {@link Category} for the given transaction type.
     *
     * @param type transaction type to sum
     * @return ordered map of category to total amount
     */
    public Map<Category, Double> getCategoryTotals(Transaction.Type type) {
        Map<Category, Double> totals = new EnumMap<>(Category.class);
        for (Transaction tx : transactions) {
            if (tx.getType() == type) {
                totals.merge(tx.getCategory(), tx.getAmount(), Double::sum);
            }
        }
        return Collections.unmodifiableMap(totals);
    }

    private double sumByType(Transaction.Type targetType) {
        double sum = 0.0;
        for (Transaction tx : transactions) {
            if (tx.getType() == targetType) {
                sum += tx.getAmount();
            }
        }
        return sum;
    }
}
