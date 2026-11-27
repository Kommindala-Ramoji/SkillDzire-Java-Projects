package com.skilldezire.expensetracker.model;

/**
 * Represents the supported financial transaction categories.
 * Each category provides a human-readable label for display in the UI.
 */
public enum Category {
    FOOD("Food & Dining"),
    TRANSPORTATION("Transportation"),
    ENTERTAINMENT("Entertainment"),
    UTILITIES("Utilities & Bills"),
    HEALTHCARE("Healthcare"),
    EDUCATION("Education"),
    SALARY("Salary & Income"),
    OTHERS("Others");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable name of this category.
     *
     * @return formatted display label
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parses a category from either its enum constant name or its display name.
     *
     * @param value raw text value
     * @return matching {@link Category}
     * @throws IllegalArgumentException if no category matches the supplied value
     */
    public static Category fromText(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Category value cannot be blank.");
        }
        String normalized = value.trim();
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(normalized)
                    || category.displayName.equalsIgnoreCase(normalized)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown category: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
