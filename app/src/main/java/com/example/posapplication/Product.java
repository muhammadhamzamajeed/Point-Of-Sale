package com.example.posapplication;

public class Product {
    public int id;
    public String name;
    public String category;
    public String emoji;
    public double price;
    public int stock;

    public Product(int id, String name, String category, String emoji, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.emoji = emoji;
        this.price = price;
        this.stock = stock;
    }
}