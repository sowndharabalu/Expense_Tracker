package model;

public enum Category {
    FOOD, TRANSPORT, UTILITIES, ENTERTAINMENT, SHOPPING, HEALTH, OTHER;
    public static Category getCategory(String category) {
        if (category==null || category.isEmpty()) {
            return OTHER;
        }
        try{
            return Category.valueOf(category.toUpperCase());
        }catch(IllegalArgumentException e){
            return OTHER;
        }
    }
}