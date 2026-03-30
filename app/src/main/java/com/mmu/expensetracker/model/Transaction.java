package com.mmu.expensetracker.model;

public class Transaction {
    private int id;
    private String title;
    private double amount;
    private String category;
    private String type;         // "income" or "expense"
    private String date;         // stored as "YYYY-MM-DD"
    private int isRecurring;     // 0 = no, 1 = yes
    private String frequency;   // "daily", "weekly", "monthly" (for recurring)
    private String firebaseKey;  // Firebase Realtime Database key
    private int synced;          // 0 = not synced, 1 = synced

    // Constructor for new transactions
    public Transaction(String title, double amount, String category,
                       String type, String date, int isRecurring, String frequency) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
        this.isRecurring = isRecurring;
        this.frequency = frequency;
        this.synced = 0;
    }

    // Full constructor (used when reading from DB)
    public Transaction(int id, String title, double amount, String category,
                       String type, String date, int isRecurring, String frequency,
                       String firebaseKey, int synced) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
        this.isRecurring = isRecurring;
        this.frequency = frequency;
        this.firebaseKey = firebaseKey;
        this.synced = synced;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getType() { return type; }
    public String getDate() { return date; }
    public int getIsRecurring() { return isRecurring; }
    public String getFrequency() { return frequency; }
    public String getFirebaseKey() { return firebaseKey; }
    public int getSynced() { return synced; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
    public void setType(String type) { this.type = type; }
    public void setDate(String date) { this.date = date; }
    public void setIsRecurring(int isRecurring) { this.isRecurring = isRecurring; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public void setFirebaseKey(String firebaseKey) { this.firebaseKey = firebaseKey; }
    public void setSynced(int synced) { this.synced = synced; }

    public boolean isExpense() { return "expense".equals(type); }
    public boolean isIncome() { return "income".equals(type); }
}