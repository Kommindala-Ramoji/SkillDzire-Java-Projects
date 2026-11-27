# ExpenseTracker

![Java](https://img.shields.io/badge/Java-SE%2011%2B-2563EB?style=flat-square&logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/UI-Java%20Swing-16A34A?style=flat-square)
![Dependencies](https://img.shields.io/badge/Dependencies-Zero%20External-0F172A?style=flat-square)
![Storage](https://img.shields.io/badge/Storage-CSV%20Persistence-64748B?style=flat-square)

A clean, modern flat-UI desktop personal finance application built with **pure Java SE and Swing**. Track income and expenses, monitor your net balance, inspect spending proportions by category, and manage your transaction history with automatic CSV persistence.

---

## Features

- **Modern Flat UI**: Crisp sidebar navigation with `CardLayout` switching, rounded white cards on a `#F8FAFC` canvas, custom-painted flat buttons, and a live header balance badge.
- **Dashboard Overview**: Real-time summary cards for **Total Income**, **Total Expenses**, and **Current Balance**, paired with horizontal category breakdown bars sorted by spending share.
- **Validated Transaction Form**: Record Income or Expense entries with category selection, ISO date (`YYYY-MM-DD`) support, description limits, and inline validation feedback.
- **Interactive History Ledger**: Styled `JTable` with zebra striping, semantic color coding (`#16A34A` for income, `#DC2626` for expense), category filtering, and confirmed deletion.
- **Zero-Dependency CSV Persistence**: Automatically loads and saves records to `data/transactions.csv` with RFC-4180-style field escaping.

---

## UI Preview

- **Sidebar & Header**: Dark slate sidebar (`#0F172A`) with active `#2563EB` navigation pills (`Dashboard`, `Add Transaction`, `History`) and a top bar displaying the current page title, balance indicator, and quick `+ New Entry` button.
- **Dashboard**: Three rounded KPI cards across the top row and an **Expense Breakdown by Category** panel underneath showing percentage bars for every spending category.
- **Add Transaction**: Centered card with Income/Expense selector, category dropdown, amount, date, and description fields with instant validation messages.
- **History**: Filterable ledger table with category dropdown, record counter, and one-click row deletion with confirmation prompt.

### Color Palette

| Token | Hex | Usage |
| :--- | :--- | :--- |
| Primary | `#2563EB` | Active navigation, primary buttons, category bars |
| Success | `#16A34A` | Income totals, inflows, confirmation messages |
| Danger | `#DC2626` | Expense totals, outflows, delete actions, errors |
| Background | `#F8FAFC` | Main workspace canvas and subtle table striping |
| Card | `#FFFFFF` | Rounded content cards, header bar, table surface |

---

## Tech Stack

- **Language**: Java SE (JDK 11+ recommended; compatible with Java 8+)
- **GUI Framework**: Java Swing & AWT (`javax.swing`, `java.awt`)
- **Storage**: Standard `java.nio.file` CSV serialization (`data/transactions.csv`)
- **Build**: Pure `javac` / `java` (no Maven, Gradle, or third-party JARs required)

---

## How to Compile & Run

Open a terminal in the project root directory (`ExpenseTracker/`):

### Windows (PowerShell / CMD)

```powershell
mkdir out -Force
javac -d out -sourcepath src\main\java src\main\java\com\skilldezire\expensetracker\ExpenseTracker.java
java -cp out com.skilldezire.expensetracker.ExpenseTracker
```

### macOS / Linux

```bash
mkdir -p out
javac -d out -sourcepath src/main/java src/main/java/com/skilldezire/expensetracker/ExpenseTracker.java
java -cp out com.skilldezire.expensetracker.ExpenseTracker
```

---

## Project Structure

```text
ExpenseTracker/
├── .gitignore
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── skilldezire/
                    └── expensetracker/
                        ├── ExpenseTracker.java
                        ├── model/
                        │   ├── Category.java
                        │   └── Transaction.java
                        ├── service/
                        │   └── TransactionService.java
                        ├── ui/
                        │   ├── DashboardPanel.java
                        │   ├── HistoryPanel.java
                        │   ├── MainFrame.java
                        │   └── TransactionPanel.java
                        └── util/
                            ├── FileHandler.java
                            └── InputValidator.java
```
