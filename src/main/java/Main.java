import model.Expense;
import repository.ExpenseRepository;
import repository.FileExpenseRepository;
import service.ExpenseService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public void main() {
        ExpenseRepository repo = new FileExpenseRepository("expenses.csv");
        ExpenseService service = new ExpenseService(repo);
        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> addExpense(sc, service);
                case "2" -> viewAll(service);
                case "3" -> viewByCategory(sc, service);
                case "4" -> viewByDateRange(sc, service);
                case "5" -> viewSummary(service);
                case "6" -> deleteExpense(sc, service);
                case "0" -> {
                    IO.println("Goodbye!👋");
                    return;
                }
                default -> IO.println("Invalid choice");
            }
        }
    }

    private static void printMenu() {
        IO.println("""
                ═══════════ EXPENSE TRACKER ═══════════
                1. Add Expense
                2. View All Expenses
                3. View by Category
                4. View by Date Range
                5. View Summary Report
                6. Delete Expense
                0. Exit
                ═══════════════════════════════════════
                Choice:""");
    }

    private static void addExpense(Scanner sc, ExpenseService service) {
        try {
            IO.println("Enter Amount: ");
            var amount = Double.parseDouble(sc.nextLine().trim());
            IO.println("Enter Category: ");
            var category = sc.nextLine().trim();
            IO.println("Enter Date (yyyy-MM-dd) or press enter for today: ");
            var dateStr = sc.nextLine().trim();
            LocalDate date = (dateStr.isEmpty()) ? LocalDate.now() : LocalDate.parse(dateStr,DTF);
            IO.println("Enter Note");
            var note = sc.nextLine().trim();
            var saved = service.addExpense(amount, category, date, note);
            IO.println("Expense Added with ID: " + saved.id());
        } catch (NumberFormatException e) {
            IO.println("Invalid amount. Please enter a valid number.");
        } catch (DateTimeParseException e) {
            IO.println("Invalid date format. Please enter a valid date.");
        } catch (IllegalArgumentException e) {
            IO.println("Error: "+e.getMessage());
        }
    }

    private static void viewAll(ExpenseService service) {
        List<Expense> expenses=service.getAllExpenses();
        if(expenses.isEmpty()){
            IO.println("No Expenses found");
            return;
        }
        printHeader();
        expenses.forEach(e->{
            printExpense(e);
            printDivider();
        });
    }

    private static void viewByCategory(Scanner sc, ExpenseService service) {
        IO.println("Categories:-\n1.Food\n2.Transport\n3.Utilities\n4.Entertainment\n5.Shopping\n6.Health\n7.Others");
        IO.println("Enter Category: ");
        var category = sc.nextLine();
        printHeader();
        service.getByCategory(category).forEach(e->{
            printExpense(e);
            printDivider();
        });
    }

    private static void viewByDateRange(Scanner sc, ExpenseService service) {
        IO.println("Dates after:");
        var startDate = LocalDate.parse(sc.nextLine(), DTF);
        IO.println("Dates before :");
        var endDate = LocalDate.parse(sc.nextLine(), DTF);
        printHeader();
        service.getByDateRange(startDate, endDate).forEach(e->{
            printExpense(e);
            printDivider();
        });
    }

    private static void viewSummary(ExpenseService service) {
        IO.println("Summary:");
        IO.println("Total Amount Spends: " + service.getTotalSpent());
        IO.println("Amount Spent by category: " + service.getTotalsByCategory());
        IO.println("Monthly sependings:");
        service.getMonthlySummary().entrySet().forEach(e->System.out.println(e.getKey()+": "+e.getValue()));
    }

    private static void deleteExpense(Scanner sc, ExpenseService service) {
        printHeader();
        service.getAllExpenses().forEach(expense -> {
            printExpense(expense);
            printDivider();
        });
        IO.println("Enter ID: ");
        var id = sc.nextLine();
        service.deleteExpense(Long.valueOf(id));
    }

    private static void printHeader(){
        String headerFormat = "| %-5s | %-12s | %-15s | %10s | %-20s |%n";
        printDivider();
        System.out.printf(headerFormat, "ID", "Date", "Category", "Amount", "Note");
        printDivider();
    }

    private static void printDivider(){
        IO.println("+-------+--------------+-----------------+------------+----------------------+");
    }
    private static void printExpense(Expense e) {
        String rowFormat = "| %-5d | %-12s | %-15s | %10.2f | %-20s |%n";
        System.out.printf(rowFormat, e.id(), e.date(), e.category(), e.amount(), e.note());
    }
}
