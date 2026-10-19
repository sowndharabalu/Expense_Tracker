package service;

import model.Category;
import model.Expense;
import repository.ExpenseRepository;

import java.time.LocalDate;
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
        return repository.findAll().stream().sorted(Comparator.comparing(Expense::date)).toList();
    }

    public List<Expense> getByCategory(String categoryStr){
        Category category = Category.getCategory(categoryStr);
        return repository.findAll().stream().filter(e->e.category().equals(category)).toList();
    }

    public List<Expense> getByDateRange(LocalDate startDate, LocalDate endDate){
        return repository.findAll().stream().filter(e->e.date().isAfter(startDate) && e.date().isBefore(endDate)).toList();
    }

    public double getTotalSpent(){
        return repository.findAll().stream().mapToDouble(Expense::amount).sum();
    }

    public Map<Category,Double> getTotalsByCategory(){
        return repository.findAll().stream().collect(Collectors.groupingBy(Expense::category,Collectors.summingDouble(Expense::amount)));
    }

    public Map<String, DoubleSummaryStatistics> getMonthlySummary(){
        return repository.findAll().stream().collect(Collectors.groupingBy(e-> String.valueOf(e.date().getMonth()),Collectors.summarizingDouble(Expense::amount)));
    }

    public boolean deleteExpense(Long id) {
        repository.delete(id);
        return repository.findById(id).isPresent();
    }
}
