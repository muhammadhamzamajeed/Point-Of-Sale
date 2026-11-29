package com.example.posapplication;

public class Order {
    public int id;
    public String date;
    public double total;
    public int itemCount;

    public Order(int id, String date, double total, int itemCount) {
        this.id = id;
        this.date = date;
        this.total = total;
        this.itemCount = itemCount;
    }
}