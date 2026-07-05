package com.example.todollist;

public class Transaction {
    private int id;
    private String title;
    private String date;
    private double amount;
    private boolean isIncome;

    public Transaction(int id, String title, String date, double amount, boolean isIncome) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.isIncome = isIncome;
    }

    // Constructor without id (for new transactions)
    public Transaction(String title, String date, double amount, boolean isIncome) {
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.isIncome = isIncome;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public double getAmount() { return amount; }
    public boolean isIncome() { return isIncome; }
}