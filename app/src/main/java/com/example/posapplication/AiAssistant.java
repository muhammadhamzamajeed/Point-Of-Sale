package com.example.posapplication;

import java.util.Locale;

public class AiAssistant {

    public static class Suggestion {
        public String category;
        public String emoji;
        public double estimatedPrice;

        public Suggestion(String category, String emoji, double estimatedPrice) {
            this.category = category;
            this.emoji = emoji;
            this.estimatedPrice = estimatedPrice;
        }
    }

    public static Suggestion suggestProductDetails(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new Suggestion("General", "📦", 1000);
        }

        String n = name.toLowerCase(Locale.US);

        if (n.contains("phone") || n.contains("mobile") || n.contains("iphone") || n.contains("samsung")) {
            return new Suggestion("Electronics", "📱", 95000);
        } else if (n.contains("laptop") || n.contains("macbook") || n.contains("pc") || n.contains("computer")) {
            return new Suggestion("Electronics", "💻", 185000);
        } else if (n.contains("earbud") || n.contains("headphone") || n.contains("airpod") || n.contains("audio")) {
            return new Suggestion("Electronics", "🎧", 6500);
        } else if (n.contains("watch") || n.contains("smartwatch")) {
            return new Suggestion("Electronics", "⌚", 12500);
        } else if (n.contains("shoe") || n.contains("sneaker") || n.contains("boot")) {
            return new Suggestion("Fashion", "👟", 5500);
        } else if (n.contains("shirt") || n.contains("jacket") || n.contains("cloth") || n.contains("pant")) {
            return new Suggestion("Fashion", "🧥", 4200);
        } else if (n.contains("glass") || n.contains("sunglass")) {
            return new Suggestion("Fashion", "🕶️", 2200);
        } else if (n.contains("coffee") || n.contains("tea") || n.contains("drink") || n.contains("juice")) {
            return new Suggestion("Beverages", "☕", 450);
        } else if (n.contains("honey") || n.contains("food") || n.contains("snack") || n.contains("oil")) {
            return new Suggestion("Grocery", "🍯", 950);
        } else if (n.contains("bag") || n.contains("wallet") || n.contains("perfume") || n.contains("spray")) {
            return new Suggestion("Accessories", "🎒", 3500);
        }

        return new Suggestion("General", "📦", 1500);
    }

    public static String generateSmartBusinessInsight(DatabaseHelper db) {
        double todaySales = db.getTodayRevenue();
        double totalSales = db.getTotalRevenue();
        int lowStock = db.getLowStockCount();
        int totalProducts = db.getProductCount();
        int totalOrders = db.getOrderCount();

        StringBuilder sb = new StringBuilder();
        sb.append("🤖 AI Business Assistant Insights:\n\n");

        if (todaySales > 0) {
            sb.append("📈 Strong Sales Day! You generated ").append(Utils.money(todaySales)).append(" in sales today.\n\n");
        } else {
            sb.append("💡 Sales Tip: Run a quick discount promotion on popular items to boost today's revenue.\n\n");
        }

        if (lowStock > 0) {
            sb.append("⚠️ Stock Alert: ").append(lowStock).append(" items are running critically low (<= 5 pcs). Tap 'Inventory' to restock now.\n\n");
        } else {
            sb.append("✅ Healthy Inventory: All ").append(totalProducts).append(" products are well stocked.\n\n");
        }

        if (totalOrders > 0) {
            double avgOrder = totalSales / Math.max(1, totalOrders);
            sb.append("📊 Average Order Value: ").append(Utils.money(avgOrder)).append(" per transaction.");
        } else {
            sb.append("🚀 Ready to sell! Open 'Store' to place your first customer order.");
        }

        return sb.toString();
    }
}
