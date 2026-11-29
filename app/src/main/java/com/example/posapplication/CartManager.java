package com.example.posapplication;

import java.util.ArrayList;

// One shared cart for the whole app (static = same list everywhere)
public class CartManager {

    public static final ArrayList<CartItem> items = new ArrayList<>();

    // Returns false if there is not enough stock
    public static boolean add(Product product) {
        for (CartItem item : items) {
            if (item.product.id == product.id) {
                if (item.qty + 1 > product.stock) {
                    return false;
                }
                item.qty++;
                return true;
            }
        }
        if (product.stock < 1) {
            return false;
        }
        items.add(new CartItem(product, 1));
        return true;
    }

    public static int count() {
        int n = 0;
        for (CartItem item : items) {
            n += item.qty;
        }
        return n;
    }

    public static double total() {
        double t = 0;
        for (CartItem item : items) {
            t += item.getSubtotal();
        }
        return t;
    }

    public static void clear() {
        items.clear();
    }
}