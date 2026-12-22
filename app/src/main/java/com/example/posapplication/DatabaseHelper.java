package com.example.posapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "smartpos.db";
    private static final int DB_VERSION = 7;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Runs once, the first time the database is created
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "first_name TEXT NOT NULL, " +
                "last_name TEXT NOT NULL, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL)");

        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "emoji TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "stock INTEGER NOT NULL, " +
                "image_uri TEXT DEFAULT '')");

        db.execSQL("CREATE TABLE orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "date TEXT NOT NULL, " +
                "total REAL NOT NULL, " +
                "item_count INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "product_name TEXT NOT NULL, " +
                "emoji TEXT NOT NULL, " +
                "qty INTEGER NOT NULL, " +
                "price REAL NOT NULL)");

        db.execSQL("CREATE TABLE audit_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL, " +
                "action_name TEXT NOT NULL, " +
                "details TEXT NOT NULL, " +
                "timestamp TEXT NOT NULL)");

        // Demo account so you can log in right away
        ContentValues user = new ContentValues();
        user.put("first_name", "System");
        user.put("last_name", "Admin");
        user.put("username", "admin");
        user.put("password", hash("admin123"));
        db.insert("users", null, user);

        // Demo products so the store is not empty
        seed(db, "Wireless Earbuds", "Electronics", "🎧", 4500, 25);
        seed(db, "Smart Watch", "Electronics", "⌚", 12000, 12);
        seed(db, "Gaming Mouse", "Electronics", "🖱️", 3200, 18);
        seed(db, "Running Shoes", "Fashion", "👟", 6500, 15);
        seed(db, "Denim Jacket", "Fashion", "🧥", 5200, 10);
        seed(db, "Sunglasses", "Fashion", "🕶️", 1800, 30);
        seed(db, "Organic Honey", "Grocery", "🍯", 950, 40);
        seed(db, "Green Tea Pack", "Grocery", "🍵", 600, 50);
        seed(db, "Travel Backpack", "Accessories", "🎒", 3800, 20);
        seed(db, "Perfume", "Accessories", "🧴", 7200, 3);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS products");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    private void seed(SQLiteDatabase db, String name, String category, String emoji, double price, int stock) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("emoji", emoji);
        v.put("price", price);
        v.put("stock", stock);
        db.insert("products", null, v);
    }

    // ---------- USERS ----------

    // Passwords are stored as salted SHA-256 hashes
    private static final String SALT = "SmartPOS_Secured_Salt_2026#";

    public static String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((SALT + text).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return text;
        }
    }

    // Returns false if the username is already registered
    public boolean registerUser(String firstName, String lastName, String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("first_name", firstName);
        v.put("last_name", lastName);
        v.put("username", username.toLowerCase(Locale.US));
        v.put("password", hash(password));
        return db.insert("users", null, v) != -1;
    }

    // Returns {id, firstName, lastName, username} or null if the login is wrong
    public String[] loginUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, first_name, last_name, username FROM users WHERE username = ? AND password = ?",
                new String[]{username.toLowerCase(Locale.US), hash(password)});
        String[] result = null;
        if (c.moveToFirst()) {
            result = new String[]{String.valueOf(c.getInt(0)), c.getString(1), c.getString(2), c.getString(3)};
        }
        c.close();
        return result;
    }

    // ---------- PRODUCTS ----------

    public boolean addProduct(String name, String category, String emoji, double price, int stock, String imageUri) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("emoji", emoji);
        v.put("price", price);
        v.put("stock", stock);
        v.put("image_uri", imageUri != null ? imageUri : "");
        return getWritableDatabase().insert("products", null, v) != -1;
    }

    public boolean addProduct(String name, String category, String emoji, double price, int stock) {
        return addProduct(name, category, emoji, price, stock, "");
    }

    public void updateProduct(int id, String name, String category, String emoji, double price, int stock, String imageUri) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("emoji", emoji);
        v.put("price", price);
        v.put("stock", stock);
        v.put("image_uri", imageUri != null ? imageUri : "");
        getWritableDatabase().update("products", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateProduct(int id, String name, String category, String emoji, double price, int stock) {
        updateProduct(id, name, category, emoji, price, stock, "");
    }

    public void deleteProduct(int id) {
        getWritableDatabase().delete("products", "id = ?", new String[]{String.valueOf(id)});
    }

    // category = "All" means no category filter
    public ArrayList<Product> searchProducts(String query, String category) {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, category, emoji, price, stock, image_uri FROM products WHERE name LIKE ?";
        ArrayList<String> args = new ArrayList<>();
        args.add("%" + query + "%");
        if (!category.equals("All")) {
            sql += " AND category = ?";
            args.add(category);
        }
        sql += " ORDER BY name";

        Cursor c = getReadableDatabase().rawQuery(sql, args.toArray(new String[0]));
        while (c.moveToNext()) {
            String img = c.getColumnCount() > 6 ? c.getString(6) : "";
            list.add(new Product(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getDouble(4), c.getInt(5), img));
        }
        c.close();
        return list;
    }

    public ArrayList<Product> getAllProducts() {
        return searchProducts("", "All");
    }

    public ArrayList<String> getCategories() {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT category FROM products ORDER BY category", null);
        while (c.moveToNext()) {
            list.add(c.getString(0));
        }
        c.close();
        return list;
    }

    // ---------- ORDERS ----------

    // Saves the order + its items and reduces stock. All or nothing (transaction).
    public boolean saveOrder(ArrayList<CartItem> cart, double total) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int itemCount = 0;
            for (CartItem item : cart) {
                itemCount += item.qty;
            }

            ContentValues order = new ContentValues();
            order.put("date", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
            order.put("total", total);
            order.put("item_count", itemCount);
            long orderId = db.insert("orders", null, order);

            for (CartItem item : cart) {
                ContentValues oi = new ContentValues();
                oi.put("order_id", orderId);
                oi.put("product_name", item.product.name);
                oi.put("emoji", item.product.emoji);
                oi.put("qty", item.qty);
                oi.put("price", item.product.price);
                db.insert("order_items", null, oi);

                db.execSQL("UPDATE products SET stock = stock - ? WHERE id = ?",
                        new Object[]{item.qty, item.product.id});
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<Order> getAllOrders() {
        ArrayList<Order> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, date, total, item_count FROM orders ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(new Order(c.getInt(0), c.getString(1), c.getDouble(2), c.getInt(3)));
        }
        c.close();
        return list;
    }

    // ---------- AUDIT LOGS ----------

    public void addAuditLog(String username, String action, String details, String timestamp) {
        ContentValues v = new ContentValues();
        v.put("username", username);
        v.put("action_name", action);
        v.put("details", details);
        v.put("timestamp", timestamp);
        getWritableDatabase().insert("audit_logs", null, v);
    }

    public ArrayList<String> getAuditLogs() {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT username, action_name, details, timestamp FROM audit_logs ORDER BY id DESC LIMIT 50", null);
        while (c.moveToNext()) {
            list.add("[" + c.getString(3) + "] " + c.getString(0) + ": " + c.getString(1) + " - " + c.getString(2));
        }
        c.close();
        return list;
    }

    // Text like "🎧 Wireless Earbuds x2 - Rs 9,000" for the order details dialog
    public String getOrderItemsText(int orderId) {
        StringBuilder sb = new StringBuilder();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT emoji, product_name, qty, price FROM order_items WHERE order_id = ?",
                new String[]{String.valueOf(orderId)});
        while (c.moveToNext()) {
            sb.append(c.getString(0)).append("  ")
                    .append(c.getString(1)).append("  x").append(c.getInt(2))
                    .append("  -  ").append(Utils.money(c.getDouble(3) * c.getInt(2)))
                    .append("\n");
        }
        c.close();
        return sb.toString().trim();
    }

    // ---------- DASHBOARD NUMBERS ----------

    private double querySum(String sql, String[] args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        double v = 0;
        if (c.moveToFirst()) {
            v = c.getDouble(0);   // NULL becomes 0
        }
        c.close();
        return v;
    }

    public double getTotalRevenue() {
        return querySum("SELECT SUM(total) FROM orders", null);
    }

    public double getTodayRevenue() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        return querySum("SELECT SUM(total) FROM orders WHERE date LIKE ?", new String[]{today + "%"});
    }

    public int getOrderCount() {
        return (int) querySum("SELECT COUNT(*) FROM orders", null);
    }

    public int getProductCount() {
        return (int) querySum("SELECT COUNT(*) FROM products", null);
    }

    public int getLowStockCount() {
        return (int) querySum("SELECT COUNT(*) FROM products WHERE stock <= 5", null);
    }
}