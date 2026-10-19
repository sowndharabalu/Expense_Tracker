package model;

import java.time.LocalDate;

public record Expense(Long id, double amount, Category category, LocalDate date,String note) {
    public Expense{
        if(amount <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        if(date==null || date.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("Date must be before now");
        }
        if(note!=null && !note.isEmpty() && note.isBlank()){
            throw new IllegalArgumentException("Note can't be blank");
        }
    }
    public String toCSV(){
        String id_2=(id==null) ? "" : id.toString();
        String note_2=(note==null) ? "" : note;
        return id_2+", "+amount+", "+category.name()+", "+date.toString()+", "+note_2;
    }
}