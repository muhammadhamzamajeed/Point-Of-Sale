package com.example.posapplication;

import java.util.ArrayList;
import java.util.List;

public class BusinessSector {

    public enum SectorType {
        MEDICAL("Medical Store / Pharmacy", "💊", 15.0, "Rx / Batch #", "Expires / Expiry Date"),
        SCHOOL("School (Fee / Books)", "🏫", 0.0, "Roll # / Student ID", "Grade / Class"),
        GENERAL("General Store", "🛍️", 5.0, "Item Code / SKU", "Standard Retail"),
        GROCERY("Grocery / Mart", "🛒", 2.0, "Barcode / Weight", "Fresh Produce"),
        RESTAURANT("Restaurant / Cafe", "🍽️", 5.0, "Table # / Token", "Kitchen Ticket"),
        SALON("Salon / Clinic", "💈", 5.0, "Token / Patient ID", "Consultant / Stylist"),
        ELECTRONICS("Electronics / Mobile", "📱", 17.0, "IMEI / Serial #", "Warranty Days"),
        HARDWARE("Hardware Store", "🔧", 10.0, "Unit / Dimension", "Trade Bulk"),
        BAKERY("Bakery & Sweets", "🥐", 5.0, "Batch / Pack Type", "Fresh Bake"),
        CLOTHING("Clothing / Boutique", "👗", 5.0, "Size / Variant", "Apparel Tag"),
        OTHER("Custom Business", "⚙️", 5.0, "Custom Ref #", "General POS");

        public final String title;
        public final String emoji;
        public final double defaultTaxRate;
        public final String customFieldLabel;
        public final String presetNote;

        SectorType(String title, String emoji, double defaultTaxRate, String customFieldLabel, String presetNote) {
            this.title = title;
            this.emoji = emoji;
            this.defaultTaxRate = defaultTaxRate;
            this.customFieldLabel = customFieldLabel;
            this.presetNote = presetNote;
        }
    }

    public static List<SectorType> getAllSectors() {
        List<SectorType> list = new ArrayList<>();
        for (SectorType st : SectorType.values()) {
            list.add(st);
        }
        return list;
    }

    public static SectorType fromName(String name) {
        if (name == null) return SectorType.GENERAL;
        for (SectorType st : SectorType.values()) {
            if (st.name().equalsIgnoreCase(name) || st.title.equalsIgnoreCase(name)) {
                return st;
            }
        }
        return SectorType.GENERAL;
    }
}
