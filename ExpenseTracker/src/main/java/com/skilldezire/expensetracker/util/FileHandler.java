package com.skilldezire.expensetracker.util;

import com.skilldezire.expensetracker.model.Category;
import com.skilldezire.expensetracker.model.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing {@link Transaction} records in a CSV file.
 * Defaults to {@code data/transactions.csv} relative to the working directory.
 */
public class FileHandler {

    private static final String DEFAULT_DATA_PATH = "data/transactions.csv";
    private static final String CSV_HEADER = "id,type,category,amount,date,description";

    private final Path filePath;

    /**
     * Creates a handler backed by {@code data/transactions.csv}.
     */
    public FileHandler() {
        this(Paths.get(DEFAULT_DATA_PATH));
    }

    /**
     * Creates a handler backed by a custom CSV file path.
     *
     * @param filePath destination CSV path
     */
    public FileHandler(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("CSV file path must not be null.");
        }
        this.filePath = filePath;
    }

    /**
     * Returns the configured storage file path.
     *
     * @return CSV file path
     */
    public Path getFilePath() {
        return filePath;
    }

    /**
     * Loads all transactions stored in the CSV file.
     * If the file does not exist yet, an empty list is returned.
     *
     * @return mutable list of loaded transactions
     * @throws IOException if the file exists but cannot be read or parsed
     */
    public List<Transaction> loadTransactions() throws IOException {
        List<Transaction> loaded = new ArrayList<>();
        if (Files.notExists(filePath)) {
            return loaded;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (lineNumber == 1 && trimmed.equalsIgnoreCase(CSV_HEADER)) {
                    continue;
                }
                Transaction tx = parseCsvLine(line, lineNumber);
                loaded.add(tx);
            }
        }
        return loaded;
    }

    /**
     * Persists the provided list of transactions to the CSV file, creating parent directories if needed.
     *
     * @param transactions transactions to serialize
     * @throws IOException if writing fails
     */
    public void saveTransactions(List<Transaction> transactions) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && Files.notExists(parent)) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Transaction tx : transactions) {
                writer.write(formatCsvLine(tx));
                writer.newLine();
            }
        }
    }

    private static Transaction parseCsvLine(String line, int lineNumber) throws IOException {
        List<String> fields = splitCsvFields(line);
        if (fields.size() != 6) {
            throw new IOException("Invalid CSV column count on line " + lineNumber);
        }
        try {
            String id = fields.get(0);
            Transaction.Type type = Transaction.Type.valueOf(fields.get(1).trim().toUpperCase());
            Category category = Category.valueOf(fields.get(2).trim().toUpperCase());
            double amount = Double.parseDouble(fields.get(3).trim());
            LocalDate date = LocalDate.parse(fields.get(4).trim());
            String description = fields.get(5);
            return new Transaction(id, type, category, amount, date, description);
        } catch (RuntimeException ex) {
            throw new IOException("Malformed transaction data on CSV line " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }

    private static String formatCsvLine(Transaction tx) {
        return String.join(",",
                escapeCsvField(tx.getId()),
                escapeCsvField(tx.getType().name()),
                escapeCsvField(tx.getCategory().name()),
                String.format(java.util.Locale.US, "%.2f", tx.getAmount()),
                escapeCsvField(tx.getDate().toString()),
                escapeCsvField(tx.getDescription())
        );
    }

    private static String escapeCsvField(String value) {
        String safe = value == null ? "" : value.replace("\r", " ").replace("\n", " ");
        boolean needsQuotes = safe.contains(",") || safe.contains("\"");
        if (!needsQuotes) {
            return safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private static List<String> splitCsvFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
