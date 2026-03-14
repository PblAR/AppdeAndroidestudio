package com.example.ecolim2.models;

public class Residuo {
    private int id;
    private String name;
    private String category;
    private double quantity;
    private String notes;
    private String date;
    private int userId;

    public Residuo() {}

    public Residuo(String name, String category, double quantity, String notes, String date, int userId) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.notes = notes;
        this.date = date;
        this.userId = userId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCategoryIcon() {
        if (category == null) return "🗑️";
        switch (category) {
            case "Reciclable":  return "♻️";
            case "Orgánico":    return "🌿";
            case "Peligroso":   return "☠️";
            case "Electrónico": return "💻";
            default:            return "🗑️";
        }
    }
}