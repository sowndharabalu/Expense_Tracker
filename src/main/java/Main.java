import model.Expense;
import repository.ExpenseRepository;
import repository.FileExpenseRepository;
import service.ExpenseService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static void main(String[] args) {
        ExpenseRepository repo=new FileExpenseRepository("expenses.csv");
        ExpenseService service=new ExpenseService(repo);
        Scanner sc=new Scanner(System.in);
        while(true){
            printMenu();
            String choice=sc.nextLine().trim();
            switch (choice){
                case "1" -> addExpense(sc,service);
                case "2" -> viewAll(service);
                case "3" -> viewByCategory(sc,service);
                case "4" -> viewByDateRange(sc,service);
                case "5" -> viewSummary(service);
                case "6" -> deleteExpense(sc,service);
                case "0" -> {
                    System.out.println("Enter choice");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }
    private static void printMenu(){
        System.out.println("""
            ═══════════ EXPENSE TRACKER ═══════════
            1. Add Expense
            2. View All Expenses
            3. View by Category
            4. View by Date Range
            5. View Summary Report
            6. Delete Expense
            0. Exit
            ═══════════════════════════════════════
            Choice: """);
    }
    private static void addExpense(Scanner sc,ExpenseService service){
        System.out.println("Enter Amount: ");
        var amount=sc.nextDouble();
        sc.nextLine();
        System.out.println("Enter Category: ");
        var category=sc.nextLine();
        System.out.println("Enter Date (yyyy-MM-dd): ");
        var date=sc.nextLine();
        System.out.println("Enter Note");
        var note=sc.nextLine();
        var id=service.addExpense(amount,category,LocalDate.parse(date,DTF),note).id();
        System.out.println("Expense Added with ID: "+id);
    }
    private static void viewAll(ExpenseService service){
        if(service.getAllExpenses().isEmpty()){
            System.out.println("No Expenses found");
        }
        service.getAllExpenses().forEach(System.out::println);
    }
    private static void viewByCategory(Scanner sc,ExpenseService service){
        System.out.println("Categories:-\n1.Food\n2.Transport\n3.Utilities\n4.Entertainment\n5.Shopping\n6.Health\n7.Others");
        System.out.println("Enter Category: ");
        var category=sc.nextLine();
        service.getByCategory(category).forEach(e->e.toCSV());
    }
    private static void viewByDateRange(Scanner sc,ExpenseService service){
        System.out.println("Dates after:");
        var startDate=LocalDate.parse(sc.nextLine(),DTF);
        System.out.println("Dates before :");
        var endDate=LocalDate.parse(sc.nextLine(),DTF);
        service.getByDateRange(startDate,endDate).forEach(e->e.toCSV());
    }
    private static void viewSummary(ExpenseService service){
        System.out.println("Summary:");
        System.out.println("Total Amount Spends: "+service.getTotalSpent());
        System.out.println("Amount Spent by category: "+service.getTotalsByCategory());
        System.out.println("Monthly Spendings: "+service.getMonthlySummary());
    }
    private static void deleteExpense(Scanner sc,ExpenseService service){
        service.getAllExpenses().forEach(e->e.toCSV());
        System.out.println("Enter ID: ");
        var id=sc.nextLine();
        service.deleteExpense(Long.valueOf(id));
    }private static void printExpense(Expense e){
        String headerFormat = "| %-5s | %-12s | %-15s | %10s | %-20s |%n";
        String rowFormat    = "| %-5d | %-12s | %-15s | %10.2f | %-20s |%n";
        String divider      = "+-------+--------------+-----------------+------------+----------------------+";
        System.out.println(divider);
        System.out.printf(headerFormat, "ID", "Date", "Category", "Amount", "Note");
        System.out.println(divider);
        System.out.printf(rowFormat, e.id(), String.valueOf(e.date()), e.amount(), e.note());
    }
}
