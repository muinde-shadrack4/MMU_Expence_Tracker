package com.mmu.expensetracker.model;

public class Budget {
    private int id;
    private String category;
    private double monthlyLimit;
    private int month;   // 1-12
    private int year;

    public Budget(String category, double monthlyLimit, int month, int year) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.month = month;
        this.year = year;
    }

    public Budget(int id, String category, double monthlyLimit, int month, int year) {
        this.id = id;
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.month = month;
        this.year = year;
    }

    // Getters
    public int getId() { return id; }
    public String getCategory() { return category; }
    public double getMonthlyLimit() { return monthlyLimit; }
    public int getMonth() { return month; }
    public int getYear() { return year; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setCategory(String category) { this.category = category; }
    public void setMonthlyLimit(double monthlyLimit) { this.monthlyLimit = monthlyLimit; }
    public void setMonth(int month) { this.month = month; }
    public void setYear(int year) { this.year = year; }
}