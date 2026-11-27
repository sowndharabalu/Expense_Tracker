# Expense Tracker

A small command-line expense tracker written in Java. It lets you record expenses, browse them, view spending summaries, and remove entries. Expense data is stored locally in a CSV file.

## Requirements

- Java 27 (the version configured in `pom.xml`)
- Maven

## Run

Open the project in a Java IDE and run `Main` from `src/main/java`. The program displays a menu; enter the number for the action you want, then follow the prompts. Choose `0` to exit.

Menu options include adding an expense, viewing all expenses, filtering by category or date range, viewing total/category/monthly summaries, and deleting an expense by ID. Dates use `yyyy-MM-dd`; when adding an expense, leaving the date blank uses today.

## Project structure

```text
src/main/java/
  Main.java                         Console menu and user input/output
  model/
    Expense.java                    Expense data and basic validation
    Category.java                   Supported expense categories
  service/
    ExpenseService.java             Expense operations, filters, and summaries
  repository/
    ExpenseRepository.java          Storage interface
    FileExpenseRepository.java      CSV-backed storage implementation
expenses.csv                        Saved expense records
pom.xml                             Maven project and Java compiler settings
```

## How the workflow fits together

`Main` reads the user's choice and delegates the requested operation to `ExpenseService`. The service applies the expense rules and queries, while `ExpenseRepository` defines the storage operations. `FileExpenseRepository` loads records from `expenses.csv` when it starts and writes the updated records back when an expense is added or deleted. The service returns results to `Main` for display.

Each CSV row stores an ID, amount, category, date, and note. If `expenses.csv` does not exist, it is created when the first change is saved. Categories are `FOOD`, `TRANSPORT`, `UTILITIES`, `ENTERTAINMENT`, `SHOPPING`, `HEALTH`, and `OTHER`; an unrecognized category is treated as `OTHER`.
