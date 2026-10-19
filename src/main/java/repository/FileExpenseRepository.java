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
        Expense newExpense = expense;
        if (expense.id() == null) {
            newExpense=new Expense(getNextId(),expense.amount(),expense.category(),expense.date(),expense.note());
            cache.add(newExpense);
        }else  {
            for(int i=0;i<cache.size();i++){
                if(cache.get(i).id().equals(expense.id())){
                    cache.set(i,newExpense);
                }
            }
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
            cache=lines.filter(line->!line.isBlank()).map(this::parseLine).collect(Collectors.toList());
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
        String[] parts=line.split(",",-1);
        Long id=parts[0].isEmpty()?null:Long.parseLong(parts[0]);
        double amount=Double.parseDouble(parts[1]);
        Category category= Category.getCategory(parts[2]);
        LocalDate date=LocalDate.parse(parts[3]);
        String note=parts[4];
        return new Expense(id,amount,category,date,note);
    }
}
