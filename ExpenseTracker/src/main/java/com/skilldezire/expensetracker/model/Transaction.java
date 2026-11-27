package com.skilldezire.expensetracker.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable domain entity representing a single income or expense record.
 */
public final class Transaction {

    /**
     * Distinguishes inflows (income) from outflows (expense).
     */
    public enum Type {
        INCOME("Income"),
        EXPENSE("Expense");

        private final String displayName;

        Type(String displayName) {
            this.displayName = displayName;
        }

        /**
         * Returns the formatted label for this transaction type.
         *
         * @return type display name
         */
        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private final String id;
    private final Type type;
    private final Category category;
    private final double amount;
    private final LocalDate date;
    private final String description;

    /**
     * Creates a new transaction with a generated unique identifier.
     *
     * @param type        transaction direction (income or expense)
     * @param category    transaction category
     * @param amount      strictly positive monetary value
     * @param date        transaction date
     * @param description short note describing the transaction
     */
    public Transaction(Type type, Category category, double amount, LocalDate date, String description) {
        this(generateShortId(), type, category, amount, date, description);
    }

    /**
     * Reconstructs a transaction with an explicit identifier (for example, when loading from disk).
     *
     * @param id          unique transaction ID
     * @param type        transaction direction (income or expense)
     * @param category    transaction category
     * @param amount      strictly positive monetary value
     * @param date        transaction date
     * @param description short note describing the transaction
     */
    public Transaction(String id, Type type, Category category, double amount, LocalDate date, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID must not be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type must not be null.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Transaction category must not be null.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException("Transaction amount must be a positive number.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Transaction date must not be null.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction description must not be empty.");
        }

        this.id = id.trim();
        this.type = type;
        this.category = category;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.date = date;
        this.description = description.trim();
    }

    private static String generateShortId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public String getId() {
        return id;
    }

    public Type getType() {
        return type;
    }

    public Category getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaction)) {
            return false;
        }
        Transaction other = (Transaction) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %.2f | %s | %s",
                id, date, type, amount, category.name(), description);
    }
}
