package service;

import model.Category;
import model.Expense;
import repository.ExpenseRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpenseService {
    private final ExpenseRepository repository;
    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Expense addExpense(double amount, String categoryStr, LocalDate date,String note){
        Category category = Category.getCategory(categoryStr);
        Expense expense=new Expense(null,amount,category,date,note);
        return repository.save(expense);
    }

    public List<Expense> getAllExpenses(){
        return repository.findAll().stream().sorted(Comparator.comparing(Expense::date).reversed()).toList();
    }

    public List<Expense> getByCategory(String categoryStr){
        Category category = Category.getCategory(categoryStr);
        return repository.findAll().stream().filter(e->e.category().equals(category)).toList();
    }

    public List<Expense> getByDateRange(LocalDate startDate, LocalDate endDate){
        return repository.findAll().stream().filter(e->!e.date().isBefore(startDate) && !e.date().isAfter(endDate)).toList();
    }

    public double getTotalSpent(){
        return repository.findAll().stream().mapToDouble(Expense::amount).sum();
    }

    public Map<Category,Double> getTotalsByCategory(){
        return repository.findAll().stream().collect(Collectors.groupingBy(Expense::category,Collectors.summingDouble(Expense::amount)));
    }

    public Map<String, DoubleSummaryStatistics> getMonthlySummary(){
        return repository.findAll().stream().collect(Collectors.groupingBy(e-> e.date().format(DateTimeFormatter.ofPattern("yyyy-MM")),Collectors.summarizingDouble(Expense::amount)));
    }

    public boolean deleteExpense(Long id) {
        boolean existed=repository.findById(id).isPresent();
        if (existed) {
            repository.delete(id);
        }
        return existed;
    }
}
