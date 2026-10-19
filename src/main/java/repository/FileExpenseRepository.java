package repository;

import model.Category;
import model.Expense;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class FileExpenseRepository implements ExpenseRepository {
    private final Path filePath;
    private List<Expense> cache;
    public FileExpenseRepository(String fileName){
        this.filePath = Paths.get(fileName);
        this.cache = new ArrayList<>();
        loadFromFile();
    }

    @Override
    public Expense save(Expense expense) {
        Expense newExpense=expense;
        if (expense.id() == null) {
            newExpense=new Expense(getNextId(),expense.amount(),expense.category(),expense.date(),expense.note());
            cache.add(newExpense);
        }else  {
            int index = IntStream.range(0,cache.size()).filter(i -> expense.id().equals(cache.get(i).id())).findFirst().orElseThrow(()->new IllegalStateException("Expense not found: "+expense.id()));
            cache.set(index,newExpense);
        }
        saveToFile();
        return newExpense;
    }

    @Override
    public Optional<Expense> findById(Long id) {
        return cache.stream().filter(expense -> expense.id().equals(id)).findFirst();
    }

    @Override
    public List<Expense> findAll() {
        return Collections.unmodifiableList(cache);
    }

    @Override
    public void delete(Long id) {
        boolean removed=cache.removeIf(expense -> expense.id().equals(id));
        if(removed) saveToFile();
    }

    @Override
    public Long getNextId() {
        return cache.stream().mapToLong(Expense::id).max().orElse(0L)+1L;
    }

    private void loadFromFile(){
        if (!Files.exists(filePath)) {
            return;
        }
        try (Stream<String> lines=Files.lines(filePath)){
            cache=lines.filter(line->!line.isBlank()).map(this::parseLine).filter(Objects::nonNull).collect(Collectors.toList());
        }catch(IOException e){
            System.err.println("File load failed: "+e.getMessage());
        }
    }
    private void saveToFile(){
        try (BufferedWriter writer=Files.newBufferedWriter(filePath, StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING)){
            for(Expense expense:cache){
                writer.write(expense.toCSV());
                writer.newLine();
            }
            writer.flush();
        }catch(IOException e){
            System.err.println("File save failed: "+e.getMessage());
        }
    }
    private Expense parseLine(String line){
        try {
            String[] parts=line.split(",",-1);
            if(parts.length<5) return null;
            Long id=parts[0].isEmpty()?null:Long.parseLong(parts[0].trim());
            double amount=Double.parseDouble(parts[1].trim());
            Category category= Category.getCategory(parts[2].trim());
            LocalDate date=LocalDate.parse(parts[3].trim());
            String note=parts[4].trim();
            return new Expense(id,amount,category,date,note);
        } catch (Exception e) {
            System.err.println("Line was corropted :"+line);
            return null;
        }
    }
}
