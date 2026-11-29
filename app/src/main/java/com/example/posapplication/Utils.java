package com.example.posapplication;

import android.content.Context;

import java.util.Locale;

public class Utils {

    // 4500 -> "Rs 4,500"   |   99.5 -> "Rs 99.50"
    public static String money(double value) {
        if (value == Math.floor(value)) {
            return String.format(Locale.US, "Rs %,.0f", value);
        }
        return String.format(Locale.US, "Rs %,.2f", value);
    }

    // Converts dp to pixels (used when we create views from Java code)
    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}